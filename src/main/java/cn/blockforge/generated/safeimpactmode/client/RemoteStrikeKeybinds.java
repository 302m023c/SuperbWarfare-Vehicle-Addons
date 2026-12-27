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
 * 远程打击快捷键：默认 Z 标记目标、X 取消标记、F7 打开已标记目标列表，
 * 以及载具雷达模式键 F8、主动扫描键 Y（均可在“控制”设置里修改）。
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RemoteStrikeKeybinds {

    public static final String CATEGORY = "key.categories.superbwarfare_vehicle_addons";

    public static final KeyMapping MARK_TARGET = new KeyMapping(
            "key.remote_strike.mark",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Z,
            CATEGORY
    );

    public static final KeyMapping UNMARK_TARGET = new KeyMapping(
            "key.remote_strike.unmark",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_X,
            CATEGORY
    );

    public static final KeyMapping OPEN_TARGETS = new KeyMapping(
            "key.remote_strike.open_targets",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F7,
            CATEGORY
    );

    /** 载具雷达：循环切换 关闭 → 被动 → 主动。 */
    public static final KeyMapping RADAR_MODE = new KeyMapping(
            "key.remote_strike.radar_mode",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_F8,
            CATEGORY
    );

    /** 载具雷达：主动模式下按此键扫描（3 秒冷却）。 */
    public static final KeyMapping RADAR_SCAN = new KeyMapping(
            "key.remote_strike.radar_scan",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Y,
            CATEGORY
    );

    private RemoteStrikeKeybinds() {
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(MARK_TARGET);
        event.register(UNMARK_TARGET);
        event.register(OPEN_TARGETS);
        event.register(RADAR_MODE);
        event.register(RADAR_SCAN);
    }
}
