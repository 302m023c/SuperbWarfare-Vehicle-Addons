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

import cn.blockforge.generated.safeimpactmode.addon.VehicleAddonManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端 → 服务器：请求打开当前骑乘的卓越前线载具的 8 格组件界面。
 * 服务端会再次校验玩家确实坐在卓越前线载具上。
 */
public final class OpenVehicleAddonMessage {

    public static void encode(OpenVehicleAddonMessage message, FriendlyByteBuf buf) {
    }

    public static OpenVehicleAddonMessage decode(FriendlyByteBuf buf) {
        return new OpenVehicleAddonMessage();
    }

    public static void handle(OpenVehicleAddonMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                VehicleAddonManager.openAddons(player);
            }
        });
        context.setPacketHandled(true);
    }
}
