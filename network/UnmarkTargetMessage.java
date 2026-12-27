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
 * 客户端 → 服务器：在“已标记目标”界面点击删除时，按目标 UUID 取消自己的标记。
 * 与视线取消标记（按实体网络 id）不同，界面中的标记可能距玩家很远，
 * 客户端不一定拥有对应实体。
 */
public final class UnmarkTargetMessage {

    private final UUID targetId;

    public UnmarkTargetMessage(UUID targetId) {
        this.targetId = targetId;
    }

    public UUID getTargetId() {
        return targetId;
    }

    public static void encode(UnmarkTargetMessage message, FriendlyByteBuf buf) {
        buf.writeUUID(message.targetId);
    }

    public static UnmarkTargetMessage decode(FriendlyByteBuf buf) {
        return new UnmarkTargetMessage(buf.readUUID());
    }

    public static void handle(UnmarkTargetMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                RemoteStrikeManager.unmarkTargetById(player, message.targetId);
            }
        });
        context.setPacketHandled(true);
    }
}
