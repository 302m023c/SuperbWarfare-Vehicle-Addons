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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/**
 * 绑定到某辆载具实体的 8 格组件容器。
 *
 * <p>数据保存在该实体的 Forge 持久化 NBT（{@code ForgeData}）里随载具一起存档；服务端菜单槽位
 * 每次改动都会写回。客户端只保留一份由原版容器同步填充的副本，不读也不写存档。</p>
 */
public final class VehicleAddonInventory extends SimpleContainer {

    public static final String TAG_ADDONS = "safe_impact_mode_addons";

    private final Entity vehicle;
    private final boolean serverSide;

    public VehicleAddonInventory(Entity vehicle) {
        super(VehicleAddonManager.SLOT_COUNT);
        this.vehicle = vehicle;
        this.serverSide = !vehicle.level().isClientSide;
        if (this.serverSide) {
            load();
        }
    }

    public Entity getVehicle() {
        return vehicle;
    }

    private void load() {
        ListTag list = vehicle.getPersistentData().getList(TAG_ADDONS, Tag.TAG_COMPOUND);
        // 不用 SimpleContainer#fromTag：它会把物品压缩到前面的槽位，丢失雷达实际安装在哪一格的信息。
        int size = Math.min(getContainerSize(), list.size());
        for (int i = 0; i < size; i++) {
            super.setItem(i, readAddonStack(list.getCompound(i)));
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        if (!VehicleAddonManager.isComponentItem(stack)) {
            return false;
        }
        if (stack.is(VehicleAddons.VEHICLE_RADAR.get())) {
            return VehicleAddonManager.canInstallRadar(vehicle);
        }
        if (stack.is(VehicleAddons.REPAIR_TOOL.get())) {
            return VehicleAddonManager.canInstallRepairTool(vehicle)
                    && !VehicleAddonManager.isBlockedByMutualExclusion(vehicle, stack.getItem());
        }
        // 主动防御只允许安装在可移动的地面主战类载具上；拦截弹不是组件，不能放进组件槽。
        return stack.is(VehicleAddons.ACTIVE_DEFENSE.get())
                && VehicleAddonManager.canInstallActiveDefense(vehicle)
                && !VehicleAddonManager.isBlockedByMutualExclusion(vehicle, stack.getItem());
    }

    @Override
    public void setChanged() {
        if (serverSide) {
            save();
        }
    }

    private void save() {
        ListTag list = new ListTag();
        for (int i = 0; i < getContainerSize(); i++) {
            ItemStack stack = getItem(i);
            list.add(stack.isEmpty() ? new CompoundTag() : stack.save(new CompoundTag()));
        }
        vehicle.getPersistentData().put(TAG_ADDONS, list);
    }

    /** 读取组件槽物品；兼容 r10 旧命名空间 safe_impact_mode:vehicle_radar 的存档。 */
    public static ItemStack readAddonStack(CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if ("safe_impact_mode:vehicle_radar".equals(tag.getString("id"))) {
            return new ItemStack(VehicleAddons.VEHICLE_RADAR.get());
        }
        return ItemStack.of(tag);
    }
}
