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

import cn.blockforge.generated.safeimpactmode.network.SafeModeNetwork;
import cn.blockforge.generated.safeimpactmode.network.SyncVehicleAbilitiesMessage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * 服务端：每 10 tick 向正在骑乘卓越前线载具的每个玩家同步其载具的主动防御 / 维修工具冷却与生效时间。
 */
public final class VehicleAbilitySync {

    private static int tickCounter;

    private VehicleAbilitySync() {
    }

    public static void onServerTick(MinecraftServer server) {
        tickCounter++;
        if (tickCounter % 10 != 0) {
            return;
        }
        long now = (long) server.getTickCount();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            Entity vehicle = VehicleAddonManager.getRiddenSuperbVehicle(player);
            if (vehicle != null) {
                send(player, vehicle, now);
            }
        }
    }

    /** 状态变化（按键开启/使用）时立刻同步一次，不等下一个 10 tick 周期。 */
    public static void syncVehicle(Entity vehicle) {
        MinecraftServer server = vehicle.getServer();
        if (server == null) {
            return;
        }
        long now = (long) server.getTickCount();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (VehicleAddonManager.getRiddenSuperbVehicle(player) == vehicle) {
                send(player, vehicle, now);
            }
        }
    }

    private static void send(ServerPlayer player, Entity vehicle, long now) {
        boolean hasActiveDefense = VehicleAddonManager.hasInstalledActiveDefense(vehicle);
        boolean hasRepairTool = VehicleAddonManager.hasInstalledRepairTool(vehicle);
        int adCooldown = hasActiveDefense
                ? ActiveDefenseManager.cooldownRemainingTicks(vehicle, now) : 0;
        int adActive = hasActiveDefense
                ? ActiveDefenseManager.activeRemainingTicks(vehicle, now) : 0;
        int repairCooldown = hasRepairTool
                ? RepairToolManager.cooldownRemainingTicks(vehicle, now) : 0;
        int repairActive = hasRepairTool
                ? RepairToolManager.activeRemainingTicks(vehicle, now) : 0;
        SafeModeNetwork.sendToPlayer(player, new SyncVehicleAbilitiesMessage(
                hasActiveDefense, hasRepairTool, adCooldown, adActive, repairCooldown, repairActive));
    }
}
