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
package cn.blockforge.generated.safeimpactmode.network;

import cn.blockforge.generated.safeimpactmode.client.ClientMarks;
import cn.blockforge.generated.safeimpactmode.strike.MarkedTarget;
import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeConfig;
import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * 服务器 → 客户端：同步某位玩家自己的标记列表（供 HUD 显示），每秒以及变化时发送。
 */
public final class SyncMarksMessage {

    private final int maxLoadDistance;
    private final int maxVisibleDistance;
    private final int highlightDistance;
    private final List<Entry> entries;

    public SyncMarksMessage(int maxLoadDistance, int maxVisibleDistance, int highlightDistance,
                            List<Entry> entries) {
        this.maxLoadDistance = maxLoadDistance;
        this.maxVisibleDistance = maxVisibleDistance;
        this.highlightDistance = highlightDistance;
        this.entries = entries;
    }

    public static SyncMarksMessage of(ServerPlayer player, RemoteStrikeData data) {
        int max = RemoteStrikeConfig.maxLoadDistance();
        int maxVisible = RemoteStrikeConfig.effectiveMaxVisibleDistance();
        int highlight = RemoteStrikeConfig.effectiveHighlightDistance();
        List<MarkedTarget> marks = data.getMarks(player.getUUID());
        List<Entry> entries = new ArrayList<>(marks.size());
        for (MarkedTarget mark : marks) {
            entries.add(new Entry(mark.entityId, mark.nameJson, mark.dimensionId,
                    mark.x, mark.y, mark.z, mark.status));
        }
        return new SyncMarksMessage(max, maxVisible, highlight, entries);
    }

    public int getMaxLoadDistance() {
        return maxLoadDistance;
    }

    /** 实际生效的最大可见距离（已按最大加载距离截断）。 */
    public int getMaxVisibleDistance() {
        return maxVisibleDistance;
    }

    /** 实际生效的高亮距离（已按最大可见距离 / 最大加载距离截断，0 表示关闭高亮）。 */
    public int getHighlightDistance() {
        return highlightDistance;
    }

    public List<Entry> getEntries() {
        return entries;
    }

    public static void encode(SyncMarksMessage message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.maxLoadDistance);
        buf.writeVarInt(message.maxVisibleDistance);
        buf.writeVarInt(message.highlightDistance);
        buf.writeVarInt(message.entries.size());
        for (Entry entry : message.entries) {
            buf.writeUUID(entry.entityId);
            buf.writeUtf(entry.nameJson == null ? "" : entry.nameJson);
            buf.writeResourceLocation(entry.dimensionId);
            buf.writeDouble(entry.x);
            buf.writeDouble(entry.y);
            buf.writeDouble(entry.z);
            buf.writeByte(entry.status);
        }
    }

    public static SyncMarksMessage decode(FriendlyByteBuf buf) {
        int max = buf.readVarInt();
        int maxVisible = buf.readVarInt();
        int highlight = buf.readVarInt();
        int size = buf.readVarInt();
        List<Entry> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            UUID entityId = buf.readUUID();
            String nameJson = buf.readUtf();
            ResourceLocation dimensionId = buf.readResourceLocation();
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            byte status = buf.readByte();
            entries.add(new Entry(entityId, nameJson, dimensionId, x, y, z, status));
        }
        return new SyncMarksMessage(max, maxVisible, highlight, entries);
    }

    public static void handle(SyncMarksMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientMarks.set(message.maxLoadDistance, message.maxVisibleDistance,
                        message.highlightDistance, message.entries)));
        context.setPacketHandled(true);
    }

    /** 网络传输用的标记条目（纯数据，名称是 JSON 文本）。 */
    public static final class Entry {
        public final UUID entityId;
        public final String nameJson;
        public final ResourceLocation dimensionId;
        public final double x;
        public final double y;
        public final double z;
        public final byte status;

        public Entry(UUID entityId, String nameJson, ResourceLocation dimensionId,
                     double x, double y, double z, byte status) {
            this.entityId = entityId;
            this.nameJson = nameJson;
            this.dimensionId = dimensionId;
            this.x = x;
            this.y = y;
            this.z = z;
            this.status = status;
        }
    }
}
