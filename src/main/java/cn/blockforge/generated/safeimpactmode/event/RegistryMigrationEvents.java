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
import cn.blockforge.generated.safeimpactmode.addon.VehicleAddons;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

/**
 * 兼容 r10 旧命名空间物品：旧存档里的 safe_impact_mode:vehicle_radar 自动映射成新注册的载具雷达，
 * 避免升级 r11+ 后旧雷达物品变成“缺失物品”或显示名称丢失。
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID)
public final class RegistryMigrationEvents {

    private RegistryMigrationEvents() {
    }

    @SubscribeEvent
    public static void onMissingMappings(MissingMappingsEvent event) {
        for (MissingMappingsEvent.Mapping<Item> mapping
                : event.getMappings(ForgeRegistries.Keys.ITEMS, "safe_impact_mode")) {
            if ("vehicle_radar".equals(mapping.getKey().getPath())) {
                mapping.remap(VehicleAddons.VEHICLE_RADAR.get());
            }
        }
    }
}
