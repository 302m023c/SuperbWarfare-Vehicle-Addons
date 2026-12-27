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

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端 → 服务器：请求当前玩家完整的安全模式开关（例如刚打开界面时）。
 */
public final class RequestSafeModeMessage {

    public RequestSafeModeMessage() {
    }

    public static void encode(RequestSafeModeMessage message, FriendlyByteBuf buf) {
        // 空消息体
    }

    public static RequestSafeModeMessage decode(FriendlyByteBuf buf) {
        return new RequestSafeModeMessage();
    }

    public static void handle(RequestSafeModeMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                SafeModeNetwork.sendToPlayer(player, SyncSafeModeMessage.of(player));
            }
        });
        context.setPacketHandled(true);
    }
}
