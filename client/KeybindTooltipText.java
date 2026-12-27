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

import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * 物品 tooltip 用：实时读取玩家当前键位绑定对应的显示文字（会随设置里的改键变化）。
 */
@OnlyIn(Dist.CLIENT)
public final class KeybindTooltipText {

    private KeybindTooltipText() {
    }

    public static Component activeDefense() {
        return VehicleAddonKeybinds.ACTIVE_DEFENSE.getTranslatedKeyMessage();
    }

    public static Component repairTool() {
        return VehicleAddonKeybinds.REPAIR_TOOL.getTranslatedKeyMessage();
    }
}
