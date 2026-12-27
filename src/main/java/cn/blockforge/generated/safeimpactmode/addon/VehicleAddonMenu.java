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

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/**
 * 8 格载具组件容器菜单：上方 8 个组件槽 + 下方标准玩家背包。
 */
public final class VehicleAddonMenu extends AbstractContainerMenu {

    public static final int ADDON_SLOT_COUNT = VehicleAddonManager.SLOT_COUNT;
    public static final int ADDON_SLOT_FIRST_X = 17;
    public static final int ADDON_SLOT_Y = 26;
    public static final int INVENTORY_FIRST_X = 8;
    public static final int INVENTORY_FIRST_Y = 84;
    public static final int HOTBAR_Y = 142;

    private final int vehicleEntityId;
    private final Container addonContainer;

    public VehicleAddonMenu(int containerId, Inventory playerInventory, int vehicleEntityId) {
        super(VehicleAddons.VEHICLE_ADDON_MENU.get(), containerId);
        this.vehicleEntityId = vehicleEntityId;
        Entity vehicle = playerInventory.player.level().getEntity(vehicleEntityId);
        this.addonContainer = vehicle == null
                ? new SimpleContainer(ADDON_SLOT_COUNT)
                : new VehicleAddonInventory(vehicle);

        for (int i = 0; i < ADDON_SLOT_COUNT; i++) {
            this.addSlot(new Slot(this.addonContainer, i, ADDON_SLOT_FIRST_X + i * 18, ADDON_SLOT_Y));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, 9 + row * 9 + col,
                        INVENTORY_FIRST_X + col * 18, INVENTORY_FIRST_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, INVENTORY_FIRST_X + col * 18, HOTBAR_Y));
        }
    }

    public int getVehicleEntityId() {
        return vehicleEntityId;
    }

    @Nullable
    public Entity getVehicle(Player player) {
        return player.level().getEntity(vehicleEntityId);
    }

    @Override
    public boolean stillValid(Player player) {
        Entity vehicle = getVehicle(player);
        return vehicle != null
                && vehicle.isAlive()
                && !vehicle.isRemoved()
                && player.isAlive()
                && player.getRootVehicle() == vehicle;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= this.slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < ADDON_SLOT_COUNT) {
            if (!this.moveItemStackTo(stack, ADDON_SLOT_COUNT, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(stack, 0, ADDON_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }
}
