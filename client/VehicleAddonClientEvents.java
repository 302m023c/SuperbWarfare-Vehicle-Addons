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

import cn.blockforge.generated.safeimpactmode.SafeImpactModeMod;
import cn.blockforge.generated.safeimpactmode.addon.VehicleAddonScreen;
import cn.blockforge.generated.safeimpactmode.network.ActivateActiveDefenseMessage;
import cn.blockforge.generated.safeimpactmode.network.UseRepairToolMessage;
import cn.blockforge.generated.safeimpactmode.network.OpenVehicleAddonMessage;
import cn.blockforge.generated.safeimpactmode.network.SafeModeNetwork;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 载具组件界面键位：平时按下向服务端请求打开当前载具的组件界面；界面已打开时则关闭它。
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID, value = Dist.CLIENT)
public final class VehicleAddonClientEvents {

    private VehicleAddonClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        while (VehicleAddonKeybinds.OPEN_VEHICLE_ADDONS.consumeClick()) {
            if (minecraft.screen instanceof VehicleAddonScreen) {
                minecraft.setScreen(null);
            } else if (minecraft.screen == null && minecraft.player != null) {
                SafeModeNetwork.sendToServer(new OpenVehicleAddonMessage());
            }
        }
        while (VehicleAddonKeybinds.ACTIVE_DEFENSE.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                SafeModeNetwork.sendToServer(new ActivateActiveDefenseMessage());
            }
        }
        while (VehicleAddonKeybinds.REPAIR_TOOL.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                SafeModeNetwork.sendToServer(new UseRepairToolMessage());
            }
        }
        while (VehicleAddonKeybinds.OPEN_HUD_SETTINGS.consumeClick()) {
            if (minecraft.screen == null && minecraft.player != null) {
                minecraft.setScreen(new HudSettingsScreen());
            }
        }
    }
}
