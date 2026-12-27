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
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/**
 * 载具附加组件快捷键：默认右中括号 ] 打开/关闭当前骑乘卓越前线载具的组件界面。
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VehicleAddonKeybinds {

    public static final String CATEGORY = "key.categories.superbwarfare_vehicle_addons";

    public static final KeyMapping OPEN_VEHICLE_ADDONS = new KeyMapping(
            "key.vehicle_addons.open",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_BRACKET,
            CATEGORY
    );

    /** 开启当前载具的主动防御（需要载具组件槽内已安装「主动防御」）。 */
    public static final KeyMapping ACTIVE_DEFENSE = new KeyMapping(
            "key.vehicle_addons.active_defense",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_LEFT_BRACKET,
            CATEGORY
    );

    /** 使用当前载具上的维修工具（需要组件槽内已安装维修工具）。 */
    public static final KeyMapping REPAIR_TOOL = new KeyMapping(
            "key.vehicle_addons.repair_tool",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_END,
            CATEGORY
    );

    /** 打开 HUD 显示设置（位置、字号）。 */
    public static final KeyMapping OPEN_HUD_SETTINGS = new KeyMapping(
            "key.vehicle_addons.open_hud_settings",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_PAGE_UP,
            CATEGORY
    );

    private VehicleAddonKeybinds() {
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_VEHICLE_ADDONS);
        event.register(ACTIVE_DEFENSE);
        event.register(REPAIR_TOOL);
        event.register(OPEN_HUD_SETTINGS);
    }
}
