/*
 * 卓越前线:载具组件 (Superb Warfare: Vehicle Addons)
 * Copyright (C) 2026 AutoMods
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License only.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: GPL-3.0-only
 */
package cn.blockforge.generated.safeimpactmode.strike;

import cn.blockforge.generated.safeimpactmode.network.SafeModeNetwork;
import cn.blockforge.generated.safeimpactmode.network.SyncRadarMessage;
import cn.blockforge.generated.safeimpactmode.addon.VehicleAddonManager;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 卓越前线载具上的载具雷达（服务端权威）。
 *
 * <ul>
 *     <li>仅当玩家坐在卓越前线载具（{@code VehicleEntity}）上时可用；</li>
 *     <li>被动模式：每隔固定时间自动扫描一次；主动模式：按扫描键触发，带冷却；关闭模式不扫描；</li>
 *     <li>扫描玩家周围一定范围内的存活实体，要求玩家眼睛到实体中心之间没有被不透明的完整方块遮挡；</li>
 *     <li>扫描到的实体在有效时间内只对扫描者本人保持服务端实体追踪（即使超出渲染距离也可见），
 *         客户端同时收到 UUID 列表并用发光轮廓高亮；</li>
 *     <li>所有状态只保存在服务端内存中，不写入存档。退出载具 / 注销时自动关闭并清理。</li>
 * </ul>
 */
public final class VehicleRadarManager {

    /** 扫描结果被追踪时额外留出的移动余量，保证实体在有效时间内不会因玩家快速移动而过早丢失。 */
    public static final int RADAR_TRACK_MARGIN = 512;
    private static final int PERIODIC_SYNC_TICKS = 20;

    private static final Map<UUID, RadarState> STATES = new HashMap<>();

    private VehicleRadarManager() {
    }

    private static final class RadarState {
        VehicleRadarMode mode = VehicleRadarMode.OFF;
        long activeCooldownEnd;
        long lastPassiveScanTick = -1_000_000L;
        long nextPassiveScanTick;
        @Nullable
        ResourceKey<Level> dimension;
        final Map<UUID, RadarContact> contacts = new LinkedHashMap<>();
    }

    private static final class RadarContact {
        long expiresAt;
    }

    private static long now(MinecraftServer server) {
        return (long) server.getTickCount();
    }

    @Nullable
    private static Entity getSuperbVehicle(ServerPlayer player) {
        Object root = player.getRootVehicle();
        if (root instanceof VehicleEntity) {
            return (Entity) root;
        }
        return null;
    }

    // ------------------------------------------------------------------
    // 客户端按键请求
    // ------------------------------------------------------------------

    /** 模式键：关闭 → 被动 → 主动 → 关闭。 */
    public static void handleModeCycle(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        Entity vehicle = getSuperbVehicle(player);
        if (vehicle == null) {
            feedback(player, "remote_strike.radar.feedback.need_vehicle");
            return;
        }
        if (!VehicleAddonManager.hasInstalledRadar(vehicle)) {
            feedback(player, "remote_strike.radar.feedback.need_radar_item");
            return;
        }
        long currentTick = now(server);
        RadarState state = STATES.computeIfAbsent(player.getUUID(), uuid -> new RadarState());
        VehicleRadarMode previous = state.mode;
        VehicleRadarMode next = previous == VehicleRadarMode.OFF
                ? VehicleRadarMode.PASSIVE
                : previous == VehicleRadarMode.PASSIVE ? VehicleRadarMode.ACTIVE : VehicleRadarMode.OFF;

        boolean cleared = !state.contacts.isEmpty();
        if (next == VehicleRadarMode.OFF) {
            state.contacts.clear();
            state.dimension = null;
        } else if (next == VehicleRadarMode.PASSIVE) {
            // 立即扫描，但被动扫描之间仍遵守最小间隔（防止靠反复开关刷扫描）。
            state.nextPassiveScanTick = Math.max(currentTick,
                    state.lastPassiveScanTick + RemoteStrikeConfig.radarPassiveIntervalTicks());
        }
        state.mode = next;
        if (next == VehicleRadarMode.OFF) {
            feedback(player, "remote_strike.radar.feedback.mode_off");
        } else if (next == VehicleRadarMode.PASSIVE) {
            feedback(player, "remote_strike.radar.feedback.mode_passive",
                    RemoteStrikeConfig.RADAR_PASSIVE_INTERVAL_SECONDS.get(),
                    RemoteStrikeConfig.radarPassiveRange(),
                    RemoteStrikeConfig.RADAR_PASSIVE_HIGHLIGHT_SECONDS.get());
        } else {
            feedback(player, "remote_strike.radar.feedback.mode_active",
                    RemoteStrikeConfig.RADAR_ACTIVE_COOLDOWN_SECONDS.get(),
                    RemoteStrikeConfig.radarActiveRange(),
                    RemoteStrikeConfig.RADAR_ACTIVE_HIGHLIGHT_SECONDS.get());
        }
        // 先同步（关闭时先让客户端取消高亮/可见），再刷新服务端追踪。
        sync(player, state, currentTick);
        if (cleared) {
            RemoteStrikeManager.refreshTracking(player);
        }
    }

    /** 主动模式的扫描键。 */
    public static void handleActiveScan(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        Entity vehicle = getSuperbVehicle(player);
        if (vehicle == null) {
            feedback(player, "remote_strike.radar.feedback.need_vehicle");
            return;
        }
        if (!VehicleAddonManager.hasInstalledRadar(vehicle)) {
            feedback(player, "remote_strike.radar.feedback.need_radar_item");
            return;
        }
        RadarState state = STATES.get(player.getUUID());
        if (state == null || state.mode != VehicleRadarMode.ACTIVE) {
            feedback(player, "remote_strike.radar.feedback.active_only");
            return;
        }
        long currentTick = now(server);
        if (currentTick < state.activeCooldownEnd) {
            feedback(player, "remote_strike.radar.feedback.active_cooldown",
                    formatTicks(state.activeCooldownEnd - currentTick));
            return;
        }
        int found = scan(player, state, VehicleRadarMode.ACTIVE, currentTick);
        state.activeCooldownEnd = currentTick + RemoteStrikeConfig.radarActiveCooldownTicks();
        // 先把本次结果同步给客户端（建立高亮集合），再刷新追踪让新实体被下发。
        sync(player, state, currentTick);
        RemoteStrikeManager.refreshTracking(player);
        feedback(player, "remote_strike.radar.feedback.active_scan", found,
                RemoteStrikeConfig.radarActiveRange(), RemoteStrikeConfig.RADAR_ACTIVE_HIGHLIGHT_SECONDS.get());
    }

    // ------------------------------------------------------------------
    // 服务端每刻处理
    // ------------------------------------------------------------------

    public static void onServerTick(MinecraftServer server) {
        long currentTick = now(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            RadarState state = STATES.get(player.getUUID());
            if (state == null) {
                continue;
            }
            Entity vehicle = getSuperbVehicle(player);
            if (vehicle == null || !VehicleAddonManager.hasInstalledRadar(vehicle)) {
                boolean wasActive = state.mode != VehicleRadarMode.OFF || !state.contacts.isEmpty();
                STATES.remove(player.getUUID());
                if (wasActive) {
                    feedback(player, vehicle == null
                            ? "remote_strike.radar.feedback.left_vehicle"
                            : "remote_strike.radar.feedback.radar_removed");
                    sync(player, null, currentTick);
                    RemoteStrikeManager.refreshTracking(player);
                }
                continue;
            }
            if (state.mode == VehicleRadarMode.OFF) {
                if (!state.contacts.isEmpty()) {
                    state.contacts.clear();
                    sync(player, state, currentTick);
                    RemoteStrikeManager.refreshTracking(player);
                }
                continue;
            }
            boolean changed = false;
            if (state.dimension != null && !state.dimension.equals(player.level().dimension())) {
                if (!state.contacts.isEmpty()) {
                    changed = true;
                }
                state.contacts.clear();
                state.dimension = player.level().dimension();
                state.nextPassiveScanTick = currentTick;
                state.lastPassiveScanTick = -1_000_000L;
            }

            if (state.mode == VehicleRadarMode.PASSIVE && currentTick >= state.nextPassiveScanTick) {
                state.lastPassiveScanTick = currentTick;
                state.nextPassiveScanTick = currentTick + RemoteStrikeConfig.radarPassiveIntervalTicks();
                scan(player, state, VehicleRadarMode.PASSIVE, currentTick);
                changed = true;
            }
            // 被动扫描后的清理放在扫描之后：高亮时长与扫描间隔相同时不会在两次扫描之间闪掉一帧。
            if (removeStaleContacts(player, state, currentTick)) {
                changed = true;
            }
            if (changed) {
                sync(player, state, currentTick);
                RemoteStrikeManager.refreshTracking(player);
            } else if (currentTick % PERIODIC_SYNC_TICKS == 0) {
                // 每秒同步一次倒计时，修正客户端本地递减的误差。
                sync(player, state, currentTick);
            }
        }
    }

    public static void onPlayerLoggedOut(ServerPlayer player) {
        STATES.remove(player.getUUID());
    }

    /** 玩家登录 / 重生时把当前雷达状态同步给客户端（通常是关闭状态）。 */
    public static void sync(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        sync(player, STATES.get(player.getUUID()), now(server));
    }

    /**
     * 供实体追踪 mixin 使用：若该实体是玩家当前雷达扫描结果且未过期，返回应使用的追踪半径；
     * 否则返回 0。只在实体已经超出原版追踪范围时才会被调用。
     */
    public static int radarTrackingRangeFor(ServerPlayer player, Entity entity) {
        if (player == null || entity == null || entity.level() != player.level()) {
            return 0;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return 0;
        }
        RadarState state = STATES.get(player.getUUID());
        if (state == null || state.mode == VehicleRadarMode.OFF) {
            return 0;
        }
        RadarContact contact = state.contacts.get(entity.getUUID());
        if (contact == null || contact.expiresAt <= now(server)) {
            return 0;
        }
        return RemoteStrikeConfig.radarTrackingRange() + RADAR_TRACK_MARGIN;
    }

    // ------------------------------------------------------------------
    // 扫描
    // ------------------------------------------------------------------

    private static int scan(ServerPlayer player, RadarState state, VehicleRadarMode mode, long currentTick) {
        ServerLevel level = player.serverLevel();
        state.dimension = level.dimension();
        int range = mode == VehicleRadarMode.PASSIVE
                ? RemoteStrikeConfig.radarPassiveRange()
                : RemoteStrikeConfig.radarActiveRange();
        int durationTicks = mode == VehicleRadarMode.PASSIVE
                ? RemoteStrikeConfig.radarPassiveHighlightTicks()
                : RemoteStrikeConfig.radarActiveHighlightTicks();
        double rangeSq = (double) range * (double) range;
        AABB area = player.getBoundingBox().inflate(range);
        Vec3 origin = player.getEyePosition(1.0F);
        List<Entity> entities = level.getEntities(player, area,
                entity -> entity != null && entity.isAlive() && !entity.isSpectator());
        int found = 0;
        for (Entity entity : entities) {
            if (entity == null || entity.isRemoved() || !entity.isAlive() || entity.isSpectator()) {
                continue;
            }
            // 雷达只扫描有战术意义的实体，不再扫出掉落物 / 经验球。
            if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
                continue;
            }
            // 雷达不扫描卓越前线的远程攻击实体（炮弹、导弹、火箭弹、炸弹、投掷物、C4、弹丸等）。
            // SBW 的这类实体都在 com.atsuishio.superbwarfare.entity.projectile 包下；
            // 可骑乘无人机 DroneEntity 属于 vehicle 包，仍可被雷达扫描。
            if (isSuperbWarfareProjectile(entity)) {
                continue;
            }
            if (VehicleRelations.isOwnVehicleRelated(player, entity)) {
                continue;
            }
            if (player.distanceToSqr(entity) > rangeSq) {
                continue;
            }
            Vec3 target = entity.getBoundingBox().getCenter();
            if (isOccludedByOpaqueBlocks(level, origin, target)) {
                continue;
            }
            UUID id = entity.getUUID();
            RadarContact contact = state.contacts.get(id);
            if (contact == null) {
                contact = new RadarContact();
                state.contacts.put(id, contact);
            }
            contact.expiresAt = currentTick + durationTicks;
            found++;
        }
        return found;
    }

    private static boolean isSuperbWarfareProjectile(Entity entity) {
        Class<?> type = entity.getClass();
        while (type != null && type != Object.class) {
            if (type.getName().startsWith("com.atsuishio.superbwarfare.entity.projectile.")) {
                return true;
            }
            type = type.getSuperclass();
        }
        return false;
    }

    private static boolean removeStaleContacts(ServerPlayer player, RadarState state, long currentTick) {
        if (state.contacts.isEmpty()) {
            return false;
        }
        ServerLevel level = player.serverLevel();
        boolean removed = false;
        Iterator<Map.Entry<UUID, RadarContact>> iterator = state.contacts.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, RadarContact> entry = iterator.next();
            if (entry.getValue().expiresAt <= currentTick) {
                iterator.remove();
                removed = true;
                continue;
            }
            Entity entity = level.getEntity(entry.getKey());
            if (entity == null || entity.isRemoved() || !entity.isAlive() || entity.isSpectator()) {
                iterator.remove();
                removed = true;
            }
        }
        return removed;
    }

    /**
     * 以玩家眼睛为起点、实体包围盒中心为终点的体素射线步进（DDA）。
     * 只有完整、不透明的方块才遮挡视线：用 {@code BlockState#isSolidRender} 判断，
     * 玻璃、树叶、水、栅栏等非完整遮挡方块不会挡住雷达。
     */
    private static boolean isOccludedByOpaqueBlocks(ServerLevel level, Vec3 from, Vec3 to) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        if (dx * dx + dy * dy + dz * dz < 1.0E-8D) {
            return false;
        }
        double absDx = Math.abs(dx);
        double absDy = Math.abs(dy);
        double absDz = Math.abs(dz);
        int x = Mth.floor(from.x);
        int y = Mth.floor(from.y);
        int z = Mth.floor(from.z);
        int endX = Mth.floor(to.x);
        int endY = Mth.floor(to.y);
        int endZ = Mth.floor(to.z);
        int stepX = dx > 0.0D ? 1 : dx < 0.0D ? -1 : 0;
        int stepY = dy > 0.0D ? 1 : dy < 0.0D ? -1 : 0;
        int stepZ = dz > 0.0D ? 1 : dz < 0.0D ? -1 : 0;
        double tDeltaX = stepX == 0 ? Double.POSITIVE_INFINITY : 1.0D / absDx;
        double tDeltaY = stepY == 0 ? Double.POSITIVE_INFINITY : 1.0D / absDy;
        double tDeltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : 1.0D / absDz;
        double tMaxX = stepX == 0 ? Double.POSITIVE_INFINITY
                : (stepX > 0 ? (x + 1 - from.x) : (from.x - x)) / absDx;
        double tMaxY = stepY == 0 ? Double.POSITIVE_INFINITY
                : (stepY > 0 ? (y + 1 - from.y) : (from.y - y)) / absDy;
        double tMaxZ = stepZ == 0 ? Double.POSITIVE_INFINITY
                : (stepZ > 0 ? (z + 1 - from.z) : (from.z - z)) / absDz;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        // 关键：不能用 level.getBlockState(pos)。ServerLevel#getBlockState 会把未加载区块同步加载出来，
        // 从玩家到远处雷达目标的一整条线段可能因此加载上百个区块。这里只读取已在内存中的区块；
        // 未加载的区块没有可碰撞的方块数据（也不在客户端真实渲染），视为不遮挡。
        int cachedChunkX = Integer.MIN_VALUE;
        int cachedChunkZ = Integer.MIN_VALUE;
        LevelChunk cachedChunk = null;
        while (true) {
            double tMin = Math.min(tMaxX, Math.min(tMaxY, tMaxZ));
            if (tMin > 1.0D) {
                return false;
            }
            if (tMaxX <= tMaxY && tMaxX <= tMaxZ) {
                x += stepX;
                tMaxX += tDeltaX;
            } else if (tMaxY <= tMaxZ) {
                y += stepY;
                tMaxY += tDeltaY;
            } else {
                z += stepZ;
                tMaxZ += tDeltaZ;
            }
            pos.set(x, y, z);
            if (x != cachedChunkX || z != cachedChunkZ) {
                cachedChunkX = x;
                cachedChunkZ = z;
                cachedChunk = level.getChunkSource().getChunkNow(x >> 4, z >> 4);
            }
            if (cachedChunk != null) {
                BlockState state = cachedChunk.getBlockState(pos);
                if (state.isSolidRender(level, pos)) {
                    return true;
                }
            }
            if (x == endX && y == endY && z == endZ) {
                return false;
            }
        }
    }

    // ------------------------------------------------------------------
    // 同步 / 反馈工具
    // ------------------------------------------------------------------

    private static void sync(ServerPlayer player, @Nullable RadarState state, long currentTick) {
        if (state == null || state.mode == VehicleRadarMode.OFF) {
            SafeModeNetwork.sendToPlayer(player, new SyncRadarMessage(VehicleRadarMode.OFF, 0, -1,
                    java.util.Collections.emptyList()));
            return;
        }
        int cooldownTicks = (int) Math.max(0L, Math.min(Integer.MAX_VALUE, state.activeCooldownEnd - currentTick));
        int nextPassiveTicks = state.mode == VehicleRadarMode.PASSIVE
                ? (int) Math.max(0L, Math.min(Integer.MAX_VALUE, state.nextPassiveScanTick - currentTick))
                : -1;
        List<SyncRadarMessage.Contact> contacts = new ArrayList<>(state.contacts.size());
        for (Map.Entry<UUID, RadarContact> entry : state.contacts.entrySet()) {
            int remaining = (int) Math.max(1L, Math.min(Integer.MAX_VALUE,
                    entry.getValue().expiresAt - currentTick));
            contacts.add(new SyncRadarMessage.Contact(entry.getKey(), remaining));
        }
        SafeModeNetwork.sendToPlayer(player,
                new SyncRadarMessage(state.mode, cooldownTicks, nextPassiveTicks, contacts));
    }

    private static String formatTicks(long ticks) {
        return String.format(Locale.ROOT, "%.1f", ticks / 20.0D);
    }

    private static void feedback(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }
}
