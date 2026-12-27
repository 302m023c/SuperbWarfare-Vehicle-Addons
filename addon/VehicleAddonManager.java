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

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData;
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeConfig;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;

/**
 * 卓越前线载具的附加组件系统（仅服务端逻辑 + 少量两端共用的数据判断）。
 *
 * <ul>
 *     <li>每辆卓越前线载具自带 8 个组件槽，数据存在载具实体的持久化 NBT 中；</li>
 *     <li>只有玩家当前骑乘的载具可以打开组件界面（键位默认 ]）；</li>
 *     <li>目前唯一的组件是「载具雷达」；能否安装由服务端配置 {@code vehicle_radar.radarBlacklist}
 *         决定：卓越前线载具默认都允许，黑名单中的载具 ID 不允许安装雷达。</li>
 *     <li>黑名单默认包含民用车辆、整活载具、武备不足的飞机和 type_63 手拉式多管火箭炮；
 *         可乘坐的炮塔（HPJ-11、TOW、舰炮等）默认允许。</li>
 * </ul>
 */
public final class VehicleAddonManager {

    public static final int SLOT_COUNT = 8;
    private VehicleAddonManager() {
    }

    /** 当前玩家骑乘的卓越前线载具本体；没有骑乘或骑的不是 SBW 载具时返回 null。 */
    @Nullable
    public static Entity getRiddenSuperbVehicle(ServerPlayer player) {
        Object root = player.getRootVehicle();
        if ((Object) root instanceof VehicleEntity) {
            return (Entity) root;
        }
        return null;
    }

    public static boolean isComponentItem(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.is(VehicleAddons.VEHICLE_RADAR.get())
                || stack.is(VehicleAddons.ACTIVE_DEFENSE.get())
                || stack.is(VehicleAddons.REPAIR_TOOL.get()));
    }

    /** 该卓越前线载具是否允许安装载具雷达：只取决于配置黑名单。 */
    public static boolean canInstallRadar(Entity vehicle) {
        if (vehicle == null) {
            return false;
        }
        if (!((Object) vehicle instanceof VehicleEntity)) {
            return false;
        }
        try {
            ResourceLocation entityTypeId = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES
                    .getKey(vehicle.getType());
            return !RemoteStrikeConfig.isRadarBlacklisted(entityTypeId);
        } catch (RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    /** 主动防御安装资格由独立配置 `active_defense.activeDefenseBlacklist` 决定。 */
    public static boolean canInstallActiveDefense(Entity vehicle) {
        if (!((Object) vehicle instanceof VehicleEntity)) {
            return false;
        }
        try {
            ResourceLocation entityTypeId = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES
                    .getKey(vehicle.getType());
            return !RemoteStrikeConfig.isActiveDefenseBlacklisted(entityTypeId);
        } catch (RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    /** 维修工具安装资格由独立配置 `repair_tool.repairToolBlacklist` 决定（默认与雷达相同，但可单独调整）。 */
    public static boolean canInstallRepairTool(Entity vehicle) {
        if (!((Object) vehicle instanceof VehicleEntity)) {
            return false;
        }
        try {
            ResourceLocation entityTypeId = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES
                    .getKey(vehicle.getType());
            return !RemoteStrikeConfig.isRepairToolBlacklisted(entityTypeId);
        } catch (RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    /** 读取载具 8 个组件槽，判断其中是否装有载具雷达。供雷达权限判断使用。 */
    public static boolean hasInstalledRadar(Entity vehicle) {
        return hasInstalledComponent(vehicle, VehicleAddons.VEHICLE_RADAR.get());
    }

    /** 读取载具 8 个组件槽，判断其中是否装有主动防御组件。 */
    public static boolean hasInstalledActiveDefense(Entity vehicle) {
        if (!hasInstalledComponent(vehicle, VehicleAddons.ACTIVE_DEFENSE.get())) {
            return false;
        }
        // 启用互斥且另一种组件也在车上时，两者都视为不可用，直到拆掉其中一个。
        return !(RemoteStrikeConfig.activeDefenseRepairMutuallyExclusive()
                && hasInstalledComponent(vehicle, VehicleAddons.REPAIR_TOOL.get()));
    }

    /** 读取载具 8 个组件槽，判断其中是否装有维修工具。 */
    public static boolean hasInstalledRepairTool(Entity vehicle) {
        if (!hasInstalledComponent(vehicle, VehicleAddons.REPAIR_TOOL.get())) {
            return false;
        }
        return !(RemoteStrikeConfig.activeDefenseRepairMutuallyExclusive()
                && hasInstalledComponent(vehicle, VehicleAddons.ACTIVE_DEFENSE.get()));
    }

    /** 主动防御与维修工具互斥配置开启时，该车辆是否已装有与待放入组件冲突的另一种组件。 */
    public static boolean isBlockedByMutualExclusion(Entity vehicle, Item incoming) {
        if (!RemoteStrikeConfig.activeDefenseRepairMutuallyExclusive()) {
            return false;
        }
        if (incoming == null) {
            return false;
        }
        if (incoming == VehicleAddons.ACTIVE_DEFENSE.get()) {
            return hasInstalledComponent(vehicle, VehicleAddons.REPAIR_TOOL.get());
        }
        if (incoming == VehicleAddons.REPAIR_TOOL.get()) {
            return hasInstalledComponent(vehicle, VehicleAddons.ACTIVE_DEFENSE.get());
        }
        return false;
    }

    public static boolean hasInstalledComponent(Entity vehicle, Item component) {
        ListTag list = vehicle.getPersistentData().getList(VehicleAddonInventory.TAG_ADDONS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = VehicleAddonInventory.readAddonStack(list.getCompound(i));
            if (!stack.isEmpty() && stack.is(component)) {
                return true;
            }
        }
        return false;
    }

    /** 服务端：为当前骑乘的卓越前线载具打开 8 格组件界面。 */
    public static void openAddons(ServerPlayer player) {
        Entity vehicle = getRiddenSuperbVehicle(player);
        if (vehicle == null || vehicle.isRemoved() || !vehicle.isAlive()) {
            player.displayClientMessage(Component.translatable("vehicle_addons.feedback.need_vehicle"), true);
            return;
        }
        int vehicleId = vehicle.getId();
        NetworkHooks.openScreen(player,
                new SimpleMenuProvider((containerId, inventory, p) ->
                        new VehicleAddonMenu(containerId, inventory, vehicleId),
                        Component.translatable("gui.safe_impact_mode.vehicle_addons.title")),
                buffer -> buffer.writeVarInt(vehicleId));
    }

    /** 载具被毁 / 玩家下车时，服务端主动关闭可能仍打开的组件界面。 */
    public static void onServerTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.containerMenu instanceof VehicleAddonMenu menu && !menu.stillValid(player)) {
                player.closeContainer();
            }
        }
    }
}
