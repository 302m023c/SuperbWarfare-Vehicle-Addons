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

import cn.blockforge.generated.safeimpactmode.SafeImpactModeMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 载具附加组件相关注册：载具雷达物品与 8 格组件容器菜单类型。
 */
public final class VehicleAddons {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, SafeImpactModeMod.MOD_ID);
    public static final RegistryObject<Item> VEHICLE_RADAR =
            ITEMS.register("vehicle_radar", VehicleRadarItem::new);
    public static final RegistryObject<Item> ACTIVE_DEFENSE =
            ITEMS.register("active_defense", ActiveDefenseItem::new);
    public static final RegistryObject<Item> INTERCEPTOR =
            ITEMS.register("interceptor", InterceptorItem::new);
    public static final RegistryObject<Item> REPAIR_TOOL =
            ITEMS.register("repair_tool", RepairToolItem::new);
    public static final RegistryObject<Item> HEAVY_ARMOR_REPAIR_MATERIAL =
            ITEMS.register("heavy_armor_repair_material",
                    () -> new RepairMaterialItem("heavy_armor_repair_material"));
    public static final RegistryObject<Item> LIGHT_ARMOR_REPAIR_MATERIAL =
            ITEMS.register("light_armor_repair_material",
                    () -> new RepairMaterialItem("light_armor_repair_material"));
    public static final RegistryObject<Item> FLIGHT_VEHICLE_REPAIR_MATERIAL =
            ITEMS.register("flight_vehicle_repair_material",
                    () -> new RepairMaterialItem("flight_vehicle_repair_material"));

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SafeImpactModeMod.MOD_ID);
    public static final RegistryObject<CreativeModeTab> ADDON_TAB =
            CREATIVE_TABS.register("vehicle_addons", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.superbwarfare_vehicle_addons.vehicle_addons"))
                    .icon(() -> new ItemStack(VEHICLE_RADAR.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(VEHICLE_RADAR.get());
                        output.accept(ACTIVE_DEFENSE.get());
                        output.accept(INTERCEPTOR.get());
                        output.accept(REPAIR_TOOL.get());
                        output.accept(HEAVY_ARMOR_REPAIR_MATERIAL.get());
                        output.accept(LIGHT_ARMOR_REPAIR_MATERIAL.get());
                        output.accept(FLIGHT_VEHICLE_REPAIR_MATERIAL.get());
                    })
                    .build());

    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, SafeImpactModeMod.MOD_ID);
    public static final RegistryObject<MenuType<VehicleAddonMenu>> VEHICLE_ADDON_MENU =
            MENU_TYPES.register("vehicle_addon", () -> IForgeMenuType.create(
                    (containerId, inventory, data) ->
                            new VehicleAddonMenu(containerId, inventory, data.readVarInt())));

    private VehicleAddons() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        MENU_TYPES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }
}
