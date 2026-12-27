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
package cn.blockforge.generated.safeimpactmode.client;

import cn.blockforge.generated.safeimpactmode.network.SyncMarksMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 客户端保存的“自己已标记目标”快照，供 HUD 和超出渲染距离的实体渲染使用。
 */
public final class ClientMarks {

    private static volatile int maxLoadDistance = 1024;
    private static volatile int maxVisibleDistance = 512;
    private static volatile int highlightDistance = 512;
    private static volatile List<ClientMark> marks = Collections.emptyList();
    private static volatile Set<UUID> markedIds = Collections.emptySet();

    private ClientMarks() {
    }

    public static void set(int maxLoadDistance, int maxVisibleDistance, int highlightDistance,
                           List<SyncMarksMessage.Entry> entries) {
        ClientMarks.maxLoadDistance = maxLoadDistance;
        ClientMarks.maxVisibleDistance = maxVisibleDistance;
        ClientMarks.highlightDistance = highlightDistance;
        List<ClientMark> parsed = new ArrayList<>(entries.size());
        Set<UUID> ids = new HashSet<>(Math.max(4, entries.size() * 2));
        for (SyncMarksMessage.Entry entry : entries) {
            Component name = null;
            if (entry.nameJson != null && !entry.nameJson.isEmpty()) {
                try {
                    name = Component.Serializer.fromJson(entry.nameJson);
                } catch (RuntimeException ignored) {
                    name = null;
                }
            }
            if (name == null) {
                name = Component.translatable("remote_strike.unknown_target");
            }
            parsed.add(new ClientMark(entry.entityId, name, entry.dimensionId,
                    entry.x, entry.y, entry.z, entry.status));
            ids.add(entry.entityId);
        }
        marks = Collections.unmodifiableList(parsed);
        markedIds = Collections.unmodifiableSet(ids);
    }

    public static List<ClientMark> getMarks() {
        return marks;
    }

    public static int getMaxLoadDistance() {
        return maxLoadDistance;
    }

    public static int getMaxVisibleDistance() {
        return maxVisibleDistance;
    }

    /** 实际生效的高亮距离；0 表示关闭高亮。 */
    public static int getHighlightDistance() {
        return highlightDistance;
    }

    public static boolean hasMarks() {
        return !markedIds.isEmpty();
    }

    public static boolean isMarked(UUID entityId) {
        return markedIds.contains(entityId);
    }

    /**
     * 该客户端实体是否是本地玩家标记的目标，且仍在最大可见距离内。
     * 客户端也做一次距离校验：服务端移除实体的数据包到达之前，
     * 超出新距离的旧实体不会再被当作需要强制渲染的目标。
     */
    public static boolean isMarkedVisibleTarget(Entity entity) {
        if (entity == null || !markedIds.contains(entity.getUUID())) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || entity.level() != minecraft.level) {
            return false;
        }
        int visible = maxVisibleDistance;
        return minecraft.player.distanceToSqr(entity) <= (double) visible * (double) visible;
    }

    /**
     * 该客户端实体是否是本地玩家标记的目标，且距离在高亮范围内。
     * 用于让实体渲染为原版“发光”轮廓（高亮），不修改实体的同步数据。
     */
    public static boolean isHighlightedTarget(Entity entity) {
        int highlight = highlightDistance;
        if (highlight <= 0 || entity == null || !markedIds.contains(entity.getUUID())) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || entity.level() != minecraft.level) {
            return false;
        }
        return minecraft.player.distanceToSqr(entity) <= (double) highlight * (double) highlight;
    }

    /**
     * 位置 {@code pos} 上是否存在被标记且可见的客户端实体。
     * 只有原版“区块未编译”的检查失败后才会调用；没有标记时立刻返回。
     */
    public static boolean isMarkedEntityAt(BlockPos pos) {
        if (markedIds.isEmpty()) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            return false;
        }
        for (Entity entity : level.entitiesForRendering()) {
            if (entity.blockPosition().equals(pos) && isMarkedVisibleTarget(entity)) {
                return true;
            }
        }
        return false;
    }

    public static final class ClientMark {
        public final UUID entityId;
        public final Component name;
        public final ResourceLocation dimensionId;
        public final double x;
        public final double y;
        public final double z;
        public final byte status;

        public ClientMark(UUID entityId, Component name, ResourceLocation dimensionId,
                          double x, double y, double z, byte status) {
            this.entityId = entityId;
            this.name = name;
            this.dimensionId = dimensionId;
            this.x = x;
            this.y = y;
            this.z = z;
            this.status = status;
        }
    }
}
