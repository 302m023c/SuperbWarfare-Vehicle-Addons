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
package cn.blockforge.generated.safeimpactmode.event;

import cn.blockforge.generated.safeimpactmode.SafeImpactModeMod;
import cn.blockforge.generated.safeimpactmode.addon.VehicleAddonManager;
import cn.blockforge.generated.safeimpactmode.addon.ActiveDefenseManager;
import cn.blockforge.generated.safeimpactmode.addon.RepairToolManager;
import cn.blockforge.generated.safeimpactmode.addon.VehicleAbilitySync;
import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeManager;
import cn.blockforge.generated.safeimpactmode.strike.VehicleRadarManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 远程打击的服务端事件：每刻维护标记的区块加载，并在登录 / 重生时把标记列表同步给客户端。
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID)
public final class RemoteStrikeServerEvents {

    private RemoteStrikeServerEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        RemoteStrikeManager.onServerTick(event.getServer());
        VehicleRadarManager.onServerTick(event.getServer());
        VehicleAddonManager.onServerTick(event.getServer());
        ActiveDefenseManager.onServerTick(event.getServer());
        RepairToolManager.onServerTick(event.getServer());
        VehicleAbilitySync.onServerTick(event.getServer());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RemoteStrikeManager.sync(player);
            VehicleRadarManager.sync(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            RemoteStrikeManager.sync(player);
            VehicleRadarManager.sync(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            VehicleRadarManager.onPlayerLoggedOut(player);
        }
    }
}
