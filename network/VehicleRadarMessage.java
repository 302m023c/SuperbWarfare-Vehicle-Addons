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

import cn.blockforge.generated.safeimpactmode.strike.VehicleRadarManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端 → 服务器：载具雷达的模式切换键（循环 关闭 / 被动 / 主动）与主动扫描键。
 */
public final class VehicleRadarMessage {

    public static final int ACTION_CYCLE = 0;
    public static final int ACTION_SCAN = 1;

    private final int action;

    public VehicleRadarMessage(int action) {
        this.action = action;
    }

    public int getAction() {
        return action;
    }

    public static void encode(VehicleRadarMessage message, FriendlyByteBuf buf) {
        buf.writeByte(message.action);
    }

    public static VehicleRadarMessage decode(FriendlyByteBuf buf) {
        return new VehicleRadarMessage(buf.readUnsignedByte());
    }

    public static void handle(VehicleRadarMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            if (message.action == ACTION_CYCLE) {
                VehicleRadarManager.handleModeCycle(player);
            } else if (message.action == ACTION_SCAN) {
                VehicleRadarManager.handleActiveScan(player);
            }
        });
        context.setPacketHandled(true);
    }
}
