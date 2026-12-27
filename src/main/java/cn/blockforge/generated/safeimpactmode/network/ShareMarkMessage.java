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

import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * 客户端（已标记目标界面）→ 服务器：把某条自己的标记分享给其他玩家。
 * mode: 0 = 同一计分板队伍，1 = 所有在线玩家，2 = 指定在线玩家（名称或 UUID）。
 */
public final class ShareMarkMessage {

    public static final int MODE_TEAM = 0;
    public static final int MODE_ALL = 1;
    public static final int MODE_PLAYER = 2;

    private final UUID entityId;
    private final int mode;
    private final String targetQuery;

    public ShareMarkMessage(UUID entityId, int mode, String targetQuery) {
        this.entityId = entityId;
        this.mode = mode;
        this.targetQuery = targetQuery == null ? "" : targetQuery;
    }

    public UUID getEntityId() {
        return entityId;
    }

    public int getMode() {
        return mode;
    }

    public String getTargetQuery() {
        return targetQuery;
    }

    public static void encode(ShareMarkMessage message, FriendlyByteBuf buf) {
        buf.writeUUID(message.entityId);
        buf.writeByte(message.mode);
        buf.writeUtf(message.targetQuery, 128);
    }

    public static ShareMarkMessage decode(FriendlyByteBuf buf) {
        return new ShareMarkMessage(buf.readUUID(), buf.readByte() & 0xFF, buf.readUtf(128));
    }

    public static void handle(ShareMarkMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                RemoteStrikeManager.shareMark(player, message.entityId, message.mode, message.targetQuery);
            }
        });
        context.setPacketHandled(true);
    }
}
