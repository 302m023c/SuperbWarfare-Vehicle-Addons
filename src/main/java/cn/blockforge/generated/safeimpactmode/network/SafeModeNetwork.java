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

import cn.blockforge.generated.safeimpactmode.SafeImpactModeMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * 安全模式的网络通道：负责客户端菜单与服务器之间同步三项开关。
 */
public final class SafeModeNetwork {

    private static final String PROTOCOL_VERSION = "9";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(SafeImpactModeMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private SafeModeNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, SetSafeModeMessage.class,
                SetSafeModeMessage::encode, SetSafeModeMessage::decode, SetSafeModeMessage::handle);
        CHANNEL.registerMessage(id++, RequestSafeModeMessage.class,
                RequestSafeModeMessage::encode, RequestSafeModeMessage::decode, RequestSafeModeMessage::handle);
        CHANNEL.registerMessage(id++, SyncSafeModeMessage.class,
                SyncSafeModeMessage::encode, SyncSafeModeMessage::decode, SyncSafeModeMessage::handle);
        CHANNEL.registerMessage(id++, MarkTargetMessage.class,
                MarkTargetMessage::encode, MarkTargetMessage::decode, MarkTargetMessage::handle);
        CHANNEL.registerMessage(id++, SyncMarksMessage.class,
                SyncMarksMessage::encode, SyncMarksMessage::decode, SyncMarksMessage::handle);
        CHANNEL.registerMessage(id++, UnmarkTargetMessage.class,
                UnmarkTargetMessage::encode, UnmarkTargetMessage::decode, UnmarkTargetMessage::handle);
        CHANNEL.registerMessage(id++, VehicleRadarMessage.class,
                VehicleRadarMessage::encode, VehicleRadarMessage::decode, VehicleRadarMessage::handle);
        CHANNEL.registerMessage(id++, SyncRadarMessage.class,
                SyncRadarMessage::encode, SyncRadarMessage::decode, SyncRadarMessage::handle);
        CHANNEL.registerMessage(id++, OpenVehicleAddonMessage.class,
                OpenVehicleAddonMessage::encode, OpenVehicleAddonMessage::decode, OpenVehicleAddonMessage::handle);
        CHANNEL.registerMessage(id++, ShareMarkMessage.class,
                ShareMarkMessage::encode, ShareMarkMessage::decode, ShareMarkMessage::handle);
        CHANNEL.registerMessage(id++, ActivateActiveDefenseMessage.class,
                ActivateActiveDefenseMessage::encode, ActivateActiveDefenseMessage::decode,
                ActivateActiveDefenseMessage::handle);
        CHANNEL.registerMessage(id++, UseRepairToolMessage.class,
                UseRepairToolMessage::encode, UseRepairToolMessage::decode, UseRepairToolMessage::handle);
        CHANNEL.registerMessage(id++, SyncVehicleAbilitiesMessage.class,
                SyncVehicleAbilitiesMessage::encode, SyncVehicleAbilitiesMessage::decode,
                SyncVehicleAbilitiesMessage::handle);
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }
}
