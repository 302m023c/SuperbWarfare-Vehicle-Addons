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
package cn.blockforge.generated.safeimpactmode.addon;

import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeConfig;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.inventory.handler.VehicleContainerHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * 载具组件「主动防御」的服务端逻辑。
 *
 * <ul>
 *     <li>每辆载具独立冷却/生效计时：开启后 8 秒（160 tick）生效，冷却 30 秒（600 tick）；</li>
 *     <li>生效期间每隔至少 0.4 秒（8 tick）消耗载具自身物品栏中的 1 发拦截弹；</li>
 *     <li>拦截范围：载具碰撞箱（包围盒）外扩 6 格内；</li>
 *     <li>无人机：消耗 1 发，造成 10 点爆炸伤害；</li>
 *     <li>C4：只有仍在空中（未贴方块/未贴实体）才消耗 1 发并直接消除；</li>
 *     <li>弹药白名单（配置 active_defense.interceptionWhitelist）：调用弹药的 causeExplode 在其空中位置起爆并移除，
 *         使来袭弹药在命中载具前被判定命中并爆炸。</li>
 * </ul>
 */
public final class ActiveDefenseManager {

    public static final int COOLDOWN_TICKS = 30 * 20;
    public static final int ACTIVE_TICKS = 8 * 20;
    public static final int INTERCEPT_INTERVAL_TICKS = 8;
    public static final double INTERCEPT_RADIUS = 6.0D;
    public static final float DRONE_DAMAGE = 10.0F;

    /**
     * 状态按载具自身的 UUID 保存（不使用玩家 UUID）。激活只是由骑乘玩家按下按键触发；
     * 之后的 8 秒生效期、30 秒冷却、消耗拦截弹与全部拦截判定都只针对该载具实体本身，
     * 不要求车上继续有玩家或任何生物（乘员全部下车也不会中止当前生效期）。
     */
    private static final Map<UUID, DefenseState> STATES = new HashMap<>();

    private enum ThreatKind {
        DRONE,
        C4,
        AMMO
    }

    private record Threat(Entity entity, ThreatKind kind) {
    }

    private static final class DefenseState {
        ResourceKey<Level> dimension;
        long activeUntil;
        long cooldownEnd;
        long lastInterceptTick;
    }

    private ActiveDefenseManager() {
    }

    private static long now(MinecraftServer server) {
        return (long) server.getTickCount();
    }

    /** 主动防御键：请求开启当前骑乘载具的主动防御。 */
    public static void activate(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        Entity vehicle = VehicleAddonManager.getRiddenSuperbVehicle(player);
        if (vehicle == null) {
            feedback(player, "active_defense.feedback.need_vehicle");
            return;
        }
        if (!VehicleAddonManager.canInstallActiveDefense(vehicle)
                || !VehicleAddonManager.hasInstalledActiveDefense(vehicle)) {
            feedback(player, "active_defense.feedback.need_component");
            return;
        }
        long currentTick = now(server);
        DefenseState state = STATES.get(vehicle.getUUID());
        if (state != null && currentTick < state.activeUntil) {
            feedback(player, "active_defense.feedback.running", formatTicks(state.activeUntil - currentTick));
            return;
        }
        if (state != null && currentTick < state.cooldownEnd) {
            feedback(player, "active_defense.feedback.cooldown", formatTicks(state.cooldownEnd - currentTick));
            return;
        }
        DefenseState started = new DefenseState();
        started.dimension = vehicle.level().dimension();
        started.activeUntil = currentTick
                + Math.max(1L, (long) RemoteStrikeConfig.activeDefenseDurationSeconds() * 20L);
        started.cooldownEnd = currentTick
                + Math.max(0L, (long) RemoteStrikeConfig.activeDefenseCooldownSeconds() * 20L);
        started.lastInterceptTick = currentTick - INTERCEPT_INTERVAL_TICKS;
        STATES.put(vehicle.getUUID(), started);
        feedback(player, "active_defense.feedback.activated",
                String.valueOf(RemoteStrikeConfig.activeDefenseDurationSeconds()),
                String.valueOf(RemoteStrikeConfig.activeDefenseCooldownSeconds()));
        VehicleAbilitySync.syncVehicle(vehicle);
    }

    /** 服务端每刻检查所有已开启的主动防御，并消耗拦截弹处理威胁。 */
    public static void onServerTick(MinecraftServer server) {
        if (STATES.isEmpty()) {
            return;
        }
        long currentTick = now(server);
        Iterator<Map.Entry<UUID, DefenseState>> iterator = STATES.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<UUID, DefenseState> entry = iterator.next();
            DefenseState state = entry.getValue();
            if (currentTick >= state.cooldownEnd && currentTick >= state.activeUntil) {
                iterator.remove();
                continue;
            }
            ServerLevel level = server.getLevel(state.dimension);
            if (level == null) {
                iterator.remove();
                continue;
            }
            Entity vehicle = level.getEntity(entry.getKey());
            if (vehicle == null || vehicle.isRemoved() || !vehicle.isAlive()
                    || !VehicleAddonManager.canInstallActiveDefense(vehicle)
                    || !VehicleAddonManager.hasInstalledActiveDefense(vehicle)) {
                iterator.remove();
                continue;
            }
            if (currentTick >= state.activeUntil) {
                continue;
            }
            if (currentTick - state.lastInterceptTick < INTERCEPT_INTERVAL_TICKS) {
                continue;
            }
            Threat threat = findThreat(level, vehicle);
            // 创造模式弹药盒（SBW Creative Ammo Box）存在，或配置 active_defense.consumeInterceptors=false 时，
            // 主动防御不消耗拦截弹，即使载具物品栏里没有拦截弹（数量为 0）也能继续拦截。
            boolean freeShot = hasCreativeAmmoBox(vehicle)
                    || !RemoteStrikeConfig.activeDefenseConsumesInterceptors();
            if (threat == null || (!freeShot && !consumeInterceptor(vehicle))) {
                continue;
            }
            if (applyInterception(level, vehicle, threat)) {
                state.lastInterceptTick = currentTick;
            }
        }
    }

    @Nullable
    private static Threat findThreat(ServerLevel level, Entity vehicle) {
        AABB area = interceptionSearchArea(vehicle);
        List<Entity> candidates = level.getEntities(vehicle, area,
                entity -> entity != null && entity.isAlive() && !entity.isRemoved());
        Threat best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity candidate : candidates) {
            ThreatKind kind = classifyThreat(candidate);
            if (kind == null) {
                continue;
            }
            // 范围判定以载具的碰撞箱总包围盒为基准（目标包围盒中心到该包围盒的距离 <= 6 格），
            // 而不是以载具中心为圆心。距离只用于范围过滤和最近的优先处理。
            double distance = distanceSqToCollisionBox(vehicle, candidate.getBoundingBox().getCenter());
            if (distance > INTERCEPT_RADIUS * INTERCEPT_RADIUS) {
                continue;
            }
            if (best == null || distance < bestDistance) {
                best = new Threat(candidate, kind);
                bestDistance = distance;
            }
        }
        return best;
    }

    public static int activeRemainingTicks(@Nullable Entity vehicle, long currentTick) {
        if (vehicle == null) {
            return 0;
        }
        DefenseState state = STATES.get(vehicle.getUUID());
        if (state == null) {
            return 0;
        }
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, state.activeUntil - currentTick));
    }

    public static int cooldownRemainingTicks(@Nullable Entity vehicle, long currentTick) {
        if (vehicle == null) {
            return 0;
        }
        DefenseState state = STATES.get(vehicle.getUUID());
        if (state == null) {
            return 0;
        }
        return (int) Math.max(0L, Math.min(Integer.MAX_VALUE, state.cooldownEnd - currentTick));
    }

    /** 广域过滤：SBW 的 getCombinedAABB 覆盖全部碰撞 OBB，再外扩 6 格。 */
    private static AABB interceptionSearchArea(Entity vehicle) {
        return collisionBox(vehicle).inflate(INTERCEPT_RADIUS);
    }

    /**
     * SBW 的碰撞箱总包围盒（所有碰撞 OBB 的联合包围盒）；如果数据/API 不可用，
     * 则退化为载具原版 AABB（仍是包围盒外扩 6 格，而不是载具中心 6 格）。
     */
    private static AABB collisionBox(Entity vehicle) {
        if ((Object) vehicle instanceof VehicleEntity superb) {
            try {
                AABB combined = superb.getCombinedAABB();
                if (combined != null) {
                    return combined;
                }
            } catch (RuntimeException | LinkageError ignored) {
                // 退化到原版 AABB。
            }
        }
        return vehicle.getBoundingBox();
    }

    /** 目标包围盒中心到载具碰撞箱包围盒的最近距离平方。 */
    private static double distanceSqToCollisionBox(Entity vehicle, Vec3 point) {
        AABB box = collisionBox(vehicle);
        double dx = Math.max(Math.max(box.minX - point.x, point.x - box.maxX), 0.0D);
        double dy = Math.max(Math.max(box.minY - point.y, point.y - box.maxY), 0.0D);
        double dz = Math.max(Math.max(box.minZ - point.z, point.z - box.maxZ), 0.0D);
        return dx * dx + dy * dy + dz * dz;
    }

    @Nullable
    private static ThreatKind classifyThreat(Entity entity) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        String path = id == null ? "" : id.getPath().toLowerCase(Locale.ROOT);
        String className = entity.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        if (path.contains("drone") || className.contains("drone")) {
            return ThreatKind.DRONE;
        }
        if (path.equals("c4") || className.equals("c4entity")) {
            return isC4Attached(entity) ? null : ThreatKind.C4;
        }
        if (RemoteStrikeConfig.isInterceptionWhitelisted(id) && findCauseExplode(entity) != null) {
            return ThreatKind.AMMO;
        }
        return null;
    }

    /** C4 已黏在方块上（inGround）或贴在实体/载具上（onEntity）时不算空中目标。 */
    private static boolean isC4Attached(Entity c4) {
        if (c4.onGround()) {
            return true;
        }
        try {
            Method onEntity = c4.getClass().getMethod("getOnEntity");
            if (Boolean.TRUE.equals(onEntity.invoke(c4))) {
                return true;
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // 继续尝试 inGround 或退化为 onGround 判断。
        }
        try {
            Method inGround = c4.getClass().getDeclaredMethod("getInGround");
            inGround.setAccessible(true);
            return Boolean.TRUE.equals(inGround.invoke(c4));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    @Nullable
    private static Method findCauseExplode(Entity entity) {
        try {
            return entity.getClass().getMethod("causeExplode", Vec3.class);
        } catch (NoSuchMethodException | SecurityException ignored) {
            return null;
        }
    }

    private static boolean consumeInterceptor(Entity vehicle) {
        if (!((Object) vehicle instanceof VehicleEntity superb)) {
            return false;
        }
        VehicleContainerHandler inventory = superb.getInventory();
        if (inventory == null) {
            return false;
        }
        for (int i = 0; i < inventory.getSlots(); i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty() && stack.is(VehicleAddons.INTERCEPTOR.get())) {
                ItemStack removed = inventory.extractItem(i, 1, false);
                return !removed.isEmpty();
            }
        }
        return false;
    }

    private static boolean hasCreativeAmmoBox(Entity vehicle) {
        if ((Object) vehicle instanceof VehicleEntity superb) {
            try {
                return superb.hasCreativeAmmoBoxCached();
            } catch (RuntimeException | LinkageError ignored) {
                return false;
            }
        }
        return false;
    }

    private static boolean applyInterception(ServerLevel level, Entity vehicle, Threat threat) {
        switch (threat.kind()) {
            case DRONE:
                threat.entity().hurt(level.damageSources().explosion(vehicle, vehicle), DRONE_DAMAGE);
                return true;
            case C4:
                threat.entity().discard();
                return true;
            case AMMO:
                Method method = findCauseExplode(threat.entity());
                if (method == null) {
                    return false;
                }
                try {
                    method.invoke(threat.entity(), threat.entity().getBoundingBox().getCenter());
                    if (!threat.entity().isRemoved()) {
                        threat.entity().discard();
                    }
                    return true;
                } catch (ReflectiveOperationException | RuntimeException ignored) {
                    return false;
                }
            default:
                return false;
        }
    }

    private static String formatTicks(long ticks) {
        return String.format(Locale.ROOT, "%.1f", ticks / 20.0D);
    }

    private static void feedback(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }
}
