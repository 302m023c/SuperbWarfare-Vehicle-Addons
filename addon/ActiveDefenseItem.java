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

import cn.blockforge.generated.safeimpactmode.client.KeybindTooltipText;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 主动防御：安装在卓越前线载具的组件槽中。骑乘该载具时按主动防御键，可在 8 秒内消耗载具物品栏中的
 * 「拦截弹」自动拦截无人机、空中 C4 与白名单内的弹药实体；每次开启后冷却 30 秒。
 */
public final class ActiveDefenseItem extends Item {

    public ActiveDefenseItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("item.superbwarfare_vehicle_addons.active_defense.tooltip1")
                .withStyle(ChatFormatting.GRAY));
        Component key = DistExecutor.unsafeCallWhenOn(Dist.CLIENT, () -> KeybindTooltipText::activeDefense);
        if (key == null) {
            key = Component.literal("[");
        }
        tooltip.add(Component.translatable("item.superbwarfare_vehicle_addons.active_defense.tooltip2", key)
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
