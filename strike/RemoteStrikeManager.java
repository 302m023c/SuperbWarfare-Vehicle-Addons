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
import cn.blockforge.generated.safeimpactmode.network.SyncMarksMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.entity.PartEntity;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * 远程打击的标记管理：
 * <ul>
 *     <li>玩家对着实体按标记键 → 记录该实体；再对着它按取消键 → 移除记录；</li>
 *     <li>被标记的实体所在区块会通过区块票据强制加载并保持实体刻，即使超出玩家的渲染距离；</li>
 *     <li>目标与标记者距离超过 {@code maxLoadDistance}（默认 1024 格）时暂时释放区块加载，
 *         拉近距离后会自动重新加载。</li>
 *     <li>标记目标与标记者距离不超过 {@code maxVisibleDistance}（默认 512 格）时，
 *         服务端会额外向标记者发送该实体的追踪数据（客户端渲染部分见客户端 mixin），
 *         使其在超出渲染距离时仍然可见。</li>
 * </ul>
 */
public final class RemoteStrikeManager {

    /** 区块票据半径：中心 3x3 区块保持实体刻，7x7 区块保持加载。 */
    public static final int TICKET_RADIUS = 3;
    private static final int MISSING_GRACE_TICKS = 100;
    private static final int PERIODIC_SYNC_TICKS = 20;
    private static final int CROSS_LEVEL_SEARCH_INTERVAL = 20;

    public static final TicketType<String> MARK_TICKET =
            TicketType.<String>create("safe_impact_mode_remote_strike", Comparator.<String>naturalOrder());

    private static long serverTicks;

    private RemoteStrikeManager() {
    }

    public static RemoteStrikeData getData(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(RemoteStrikeData::load, RemoteStrikeData::new, RemoteStrikeData.DATA_NAME);
    }

    // ------------------------------------------------------------------
    // 标记 / 取消标记
    // ------------------------------------------------------------------

    public static boolean markTarget(ServerPlayer player, @Nullable Entity rawTarget) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        Entity target = resolveRoot(rawTarget);
        if (target == null || target.isRemoved() || !target.isAlive()) {
            feedback(player, "remote_strike.feedback.no_target");
            return false;
        }
        if (target == player) {
            feedback(player, "remote_strike.feedback.self");
            return false;
        }
        if (!target.level().dimension().equals(player.level().dimension())) {
            feedback(player, "remote_strike.feedback.different_dimension");
            return false;
        }
        int maxDistance = RemoteStrikeConfig.maxLoadDistance();
        double distSq = player.distanceToSqr(target);
        if (distSq > (double) maxDistance * (double) maxDistance) {
            feedback(player, "remote_strike.feedback.too_far", maxDistance);
            return false;
        }

        RemoteStrikeData data = getData(server);
        MarkedTarget existing = data.findMark(player.getUUID(), target.getUUID());
        if (existing != null) {
            existing.dimensionId = target.level().dimension().location();
            existing.x = target.getX();
            existing.y = target.getY();
            existing.z = target.getZ();
            existing.nameJson = serializeName(target);
            data.setDirty();
            feedback(player, "remote_strike.feedback.already_marked", target.getDisplayName());
            sync(player, data);
            refreshTracking(player);
            return true;
        }

        int limit = RemoteStrikeConfig.maxMarksPerPlayer();
        if (data.getMarks(player.getUUID()).size() >= limit) {
            feedback(player, "remote_strike.feedback.limit", limit);
            return false;
        }

        MarkedTarget mark = new MarkedTarget(
                player.getUUID(),
                target.getUUID(),
                target.level().dimension().location(),
                target.getX(),
                target.getY(),
                target.getZ(),
                serializeName(target)
        );
        data.addMark(mark);
        if (target.level() instanceof ServerLevel serverLevel) {
            addTicket(serverLevel, mark, target.chunkPosition());
        }
        data.setDirty();
        feedback(player, "remote_strike.feedback.marked",
                target.getDisplayName(), (int) Math.round(Math.sqrt(distSq)));
        sync(player, data);
        refreshTracking(player);
        return true;
    }

    public static boolean unmarkTarget(ServerPlayer player, @Nullable Entity rawTarget) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        Entity target = resolveRoot(rawTarget);
        if (target == null) {
            feedback(player, "remote_strike.feedback.no_target");
            return false;
        }
        return unmarkTargetById(player, target.getUUID());
    }

    /**
     * 按实体 UUID 取消标记。供“已标记目标”界面使用：目标可能非常远、
     * 甚至当前没有对应的客户端实体，因此界面上是根据标记记录里的 UUID 来删除的。
     */
    public static boolean unmarkTargetById(ServerPlayer player, @Nullable UUID entityId) {
        MinecraftServer server = player.getServer();
        if (server == null || entityId == null) {
            return false;
        }
        RemoteStrikeData data = getData(server);
        MarkedTarget removed = data.removeMark(player.getUUID(), entityId);
        if (removed == null) {
            feedback(player, "remote_strike.feedback.not_marked");
            return false;
        }
        releaseTicket(server, removed);
        data.setDirty();
        feedback(player, "remote_strike.feedback.unmarked", removed.displayName());
        // 先让服务端发移除实体包（此时客户端还保留标记，能正确走完客户端 tick 清理），再同步新标记列表。
        refreshTracking(player);
        sync(player, data);
        return true;
    }

    public static int clearMarks(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return 0;
        }
        RemoteStrikeData data = getData(server);
        List<MarkedTarget> removed = data.removeAllMarks(player.getUUID());
        for (MarkedTarget mark : removed) {
            releaseTicket(server, mark);
        }
        if (!removed.isEmpty()) {
            data.setDirty();
            refreshTracking(player);
            sync(player, data);
        }
        return removed.size();
    }

    public static List<MarkedTarget> getMarks(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return Collections.emptyList();
        }
        return getData(server).getMarks(player.getUUID());
    }

    /**
     * 从标记界面把一条自己的标记分享给其他在线玩家。
     * mode: 0 = 同一计分板队伍，1 = 所有在线玩家，2 = 指定在线玩家（名称或 UUID）。
     * 实际做法是为接收者创建一条同目标、同坐标的独立标记记录（拥有者为接收者），
     * 因而接收者会得到同样的 HUD、区块票据、可见性与高亮；发送者之后取消自己的标记不会影响接收者。
     */
    public static void shareMark(ServerPlayer sender, @Nullable UUID entityId, int mode, @Nullable String targetQuery) {
        MinecraftServer server = sender.getServer();
        if (server == null || entityId == null) {
            return;
        }
        RemoteStrikeData data = getData(server);
        MarkedTarget source = data.findMark(sender.getUUID(), entityId);
        if (source == null) {
            feedbackChat(sender, "remote_strike.share.feedback.not_marked");
            return;
        }
        List<ServerPlayer> recipients = new ArrayList<>();
        if (mode == 0) {
            PlayerTeam team = server.getScoreboard().getPlayersTeam(sender.getScoreboardName());
            if (team == null) {
                feedbackChat(sender, "remote_strike.share.feedback.no_team");
                return;
            }
            for (ServerPlayer online : server.getPlayerList().getPlayers()) {
                if (online != sender && team.getPlayers().contains(online.getScoreboardName())) {
                    recipients.add(online);
                }
            }
            if (recipients.isEmpty()) {
                feedbackChat(sender, "remote_strike.share.feedback.no_recipients");
                return;
            }
        } else if (mode == 1) {
            for (ServerPlayer online : server.getPlayerList().getPlayers()) {
                if (online != sender) {
                    recipients.add(online);
                }
            }
            if (recipients.isEmpty()) {
                feedbackChat(sender, "remote_strike.share.feedback.no_recipients");
                return;
            }
        } else if (mode == 2) {
            ServerPlayer target = findOnlinePlayer(server, targetQuery);
            if (target == null) {
                feedbackChat(sender, "remote_strike.share.feedback.player_not_found");
                return;
            }
            if (target == sender) {
                feedbackChat(sender, "remote_strike.share.feedback.self");
                return;
            }
            recipients.add(target);
        } else {
            return;
        }

        int added = 0;
        int skipped = 0;
        int limit = RemoteStrikeConfig.maxMarksPerPlayer();
        int maxLoad = RemoteStrikeConfig.maxLoadDistance();
        for (ServerPlayer recipient : recipients) {
            if (recipient == sender) {
                continue;
            }
            if (data.findMark(recipient.getUUID(), entityId) != null
                    || data.getMarks(recipient.getUUID()).size() >= limit) {
                skipped++;
                continue;
            }
            MarkedTarget copy = new MarkedTarget(recipient.getUUID(), source.entityId,
                    source.dimensionId, source.x, source.y, source.z, source.nameJson);
            if (!data.addMark(copy)) {
                skipped++;
                continue;
            }
            tickMark(server, data, copy, maxLoad);
            added++;
            sync(recipient, data);
            refreshTracking(recipient);
            feedbackChat(recipient, "remote_strike.share.feedback.received",
                    sender.getDisplayName(), source.displayName());
        }
        if (added == 0) {
            feedbackChat(sender, "remote_strike.share.feedback.nobody_added", skipped);
        } else {
            feedbackChat(sender, "remote_strike.share.feedback.sent", source.displayName(), added, skipped);
        }
    }

    @Nullable
    private static ServerPlayer findOnlinePlayer(MinecraftServer server, @Nullable String query) {
        if (query == null) {
            return null;
        }
        String text = query.trim();
        if (text.isEmpty()) {
            return null;
        }
        UUID uuid = parseUuid(text);
        if (uuid != null) {
            ServerPlayer byUuid = server.getPlayerList().getPlayer(uuid);
            if (byUuid != null) {
                return byUuid;
            }
        }
        for (ServerPlayer online : server.getPlayerList().getPlayers()) {
            if (online.getGameProfile().getName().equalsIgnoreCase(text)
                    || online.getScoreboardName().equalsIgnoreCase(text)) {
                return online;
            }
        }
        return null;
    }

    @Nullable
    private static UUID parseUuid(String text) {
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException ignored) {
            // 继续尝试去掉连字符的 32 位 UUID。
        }
        if (text.length() == 32) {
            String dashed = text.substring(0, 8) + "-" + text.substring(8, 12) + "-"
                    + text.substring(12, 16) + "-" + text.substring(16, 20) + "-" + text.substring(20);
            try {
                return UUID.fromString(dashed);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return null;
    }

    private static void feedbackChat(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), false);
    }

    /**
     * 判断 {@code entity} 是否是 {@code player} 标记的目标，且与玩家距离不超过给定可见距离。
     * 仅服务端使用：供 {@code ChunkMap$TrackedEntity#updatePlayer} 的追踪范围扩展调用。
     */
    public static boolean isMarkedTargetVisibleTo(ServerPlayer player, Entity entity, int visibleDistance) {
        if (player == null || entity == null || player == entity || visibleDistance <= 0) {
            return false;
        }
        if (!(entity.level() instanceof ServerLevel level)) {
            return false;
        }
        if (!level.dimension().equals(player.level().dimension())) {
            return false;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        MarkedTarget mark = getData(server).findMark(player.getUUID(), entity.getUUID());
        if (mark == null) {
            return false;
        }
        return player.distanceToSqr(entity) <= (double) visibleDistance * (double) visibleDistance;
    }

    /**
     * 让服务端立刻重新评估该玩家的实体追踪（等同于原版在玩家每次移动时做的更新）。
     * 标记 / 取消标记或可见距离变化后调用，目标会立即出现或消失，不必等玩家先移动。
     */
    public static void refreshTracking(ServerPlayer player) {
        if (player == null || player.isRemoved()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (level != null) {
            level.getChunkSource().move(player);
        }
    }

    public static void refreshAllTracking(MinecraftServer server) {
        if (server == null) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            refreshTracking(player);
        }
    }

    /** 把最新的配置（含最大可见距离）立即同步给所有有标记的在线玩家。 */
    public static void syncAll(MinecraftServer server) {
        if (server == null) {
            return;
        }
        RemoteStrikeData data = getData(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!data.getMarks(player.getUUID()).isEmpty()) {
                sync(player, data);
            }
        }
    }

    /** 供 Mixin 使用：判断实体是否被任意玩家标记。 */
    public static boolean isEntityMarked(Entity entity) {
        if (entity.level().isClientSide()) {
            return false;
        }
        MinecraftServer server = entity.getServer();
        if (server == null) {
            return false;
        }
        return getData(server).isMarked(entity.getUUID());
    }

    // ------------------------------------------------------------------
    // 服务端每刻处理
    // ------------------------------------------------------------------

    public static void onServerTick(MinecraftServer server) {
        serverTicks++;
        RemoteStrikeData data = getData(server);
        int maxDistance = RemoteStrikeConfig.maxLoadDistance();
        boolean dirty = false;
        for (MarkedTarget mark : data.getAllMarks()) {
            if (tickMark(server, data, mark, maxDistance)) {
                dirty = true;
            }
        }
        if (dirty) {
            data.setDirty();
        }
        if (serverTicks % PERIODIC_SYNC_TICKS == 0) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!data.getMarks(player.getUUID()).isEmpty()) {
                    sync(player, data);
                }
            }
        }
    }

    private static boolean tickMark(MinecraftServer server, RemoteStrikeData data,
                                    MarkedTarget mark, int maxDistance) {
        ServerLevel level = server.getLevel(mark.dimensionKey());
        if (level == null) {
            releaseTicket(server, mark);
            mark.status = MarkedTarget.STATUS_OUT_OF_RANGE;
            mark.missingTicks = 0;
            return false;
        }

        Entity entity = level.getEntity(mark.entityId);
        if (entity != null && (entity.isRemoved() || !entity.isAlive())) {
            entity = null;
        }
        // 目标可能通过传送门等方式去了别的维度，定期在所有维度里找一下
        if (entity == null && serverTicks % CROSS_LEVEL_SEARCH_INTERVAL == 0) {
            Entity found = findInOtherLevels(server, level.dimension(), mark.entityId);
            if (found != null) {
                entity = found;
                level = (ServerLevel) found.level();
                mark.dimensionId = level.dimension().location();
            }
        }

        ServerPlayer owner = server.getPlayerList().getPlayer(mark.ownerId);
        double tx = entity != null ? entity.getX() : mark.x;
        double ty = entity != null ? entity.getY() : mark.y;
        double tz = entity != null ? entity.getZ() : mark.z;
        boolean inRange;
        if (owner == null) {
            // 标记者离线时没有距离参照，保持上一次的加载状态
            inRange = true;
        } else if (owner.level().dimension().equals(level.dimension())) {
            inRange = owner.distanceToSqr(tx, ty, tz) <= (double) maxDistance * (double) maxDistance;
        } else {
            inRange = false;
        }
        if (!inRange) {
            releaseTicket(server, mark);
            mark.status = MarkedTarget.STATUS_OUT_OF_RANGE;
            mark.missingTicks = 0;
            return false;
        }

        ChunkPos chunk = entity != null ? entity.chunkPosition()
                : new ChunkPos(BlockPos.containing(tx, ty, tz));
        boolean ticketChanged = false;
        if (!mark.ticketActive || mark.ticketChunk == null || !chunk.equals(mark.ticketChunk)
                || mark.ticketDimension == null || !mark.ticketDimension.equals(level.dimension())) {
            releaseTicket(server, mark);
            addTicket(level, mark, chunk);
            mark.missingTicks = 0;
            ticketChanged = true;
        }

        if (entity != null) {
            double oldX = mark.x;
            double oldY = mark.y;
            double oldZ = mark.z;
            mark.x = entity.getX();
            mark.y = entity.getY();
            mark.z = entity.getZ();
            if (serverTicks % PERIODIC_SYNC_TICKS == 0) {
                mark.nameJson = serializeName(entity);
            }
            mark.status = MarkedTarget.STATUS_LOADED;
            mark.missingTicks = 0;
            return ticketChanged
                    || Math.abs(oldX - mark.x) > 1.0E-3
                    || Math.abs(oldY - mark.y) > 1.0E-3
                    || Math.abs(oldZ - mark.z) > 1.0E-3;
        }

        // 目标暂时没找到：先等区块加载，区块加载完成后给 5 秒宽限
        boolean chunkLoaded = level.getChunkSource().getChunkNow(chunk.x, chunk.z) != null
                && level.areEntitiesLoaded(chunk.toLong());
        if (chunkLoaded) {
            mark.status = MarkedTarget.STATUS_MISSING;
            mark.missingTicks++;
            if (mark.missingTicks > MISSING_GRACE_TICKS) {
                data.removeMark(mark.ownerId, mark.entityId);
                releaseTicket(server, mark);
                if (owner != null) {
                    feedback(owner, "remote_strike.feedback.target_lost", mark.displayName());
                    sync(owner, data);
                }
                return true;
            }
        } else {
            mark.status = MarkedTarget.STATUS_LOADING;
            mark.missingTicks = 0;
        }
        return ticketChanged;
    }

    @Nullable
    private static Entity findInOtherLevels(MinecraftServer server, ResourceKey<Level> excluded, UUID entityId) {
        for (Object object : server.getAllLevels()) {
            if (object instanceof ServerLevel level && !level.dimension().equals(excluded)) {
                Entity entity = level.getEntity(entityId);
                if (entity != null && !entity.isRemoved() && entity.isAlive()) {
                    return entity;
                }
            }
        }
        return null;
    }

    private static void addTicket(ServerLevel level, MarkedTarget mark, ChunkPos chunk) {
        level.getChunkSource().addRegionTicket(MARK_TICKET, chunk, TICKET_RADIUS, mark.ticketKey());
        mark.ticketActive = true;
        mark.ticketDimension = level.dimension();
        mark.ticketChunk = chunk;
    }

    private static void releaseTicket(MinecraftServer server, MarkedTarget mark) {
        if (!mark.ticketActive) {
            return;
        }
        if (mark.ticketDimension != null && mark.ticketChunk != null) {
            ServerLevel level = server.getLevel(mark.ticketDimension);
            if (level != null) {
                level.getChunkSource().removeRegionTicket(
                        MARK_TICKET, mark.ticketChunk, TICKET_RADIUS, mark.ticketKey());
            }
        }
        mark.ticketActive = false;
        mark.ticketDimension = null;
        mark.ticketChunk = null;
    }

    // ------------------------------------------------------------------
    // 工具方法
    // ------------------------------------------------------------------

    public static void sync(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        sync(player, getData(server));
    }

    public static void sync(ServerPlayer player, RemoteStrikeData data) {
        SafeModeNetwork.sendToPlayer(player, SyncMarksMessage.of(player, data));
    }

    /** 把部件实体（卓越前线载具的分部件等）追溯到本体实体。 */
    @Nullable
    public static Entity resolveRoot(@Nullable Entity entity) {
        Entity current = entity;
        for (int depth = 0; depth < 8 && current != null; depth++) {
            if (!(current instanceof PartEntity<?> part)) {
                break;
            }
            current = part.getParent();
        }
        return current;
    }

    public static String serializeName(Entity entity) {
        try {
            return Component.Serializer.toJson(entity.getDisplayName());
        } catch (RuntimeException ignored) {
            return "";
        }
    }

    private static void feedback(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable(key, args), true);
    }
}
