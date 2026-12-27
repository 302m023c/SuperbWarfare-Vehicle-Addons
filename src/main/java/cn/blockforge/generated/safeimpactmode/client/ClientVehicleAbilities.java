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

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.Minecraft;

/**
 * 客户端 HUD 使用的主动防御 / 维修工具状态。由 SyncVehicleAbilitiesMessage 刷新；
 * 本地每 tick 递减倒计时，服务端每 10 tick 重新同步纠正。只有骑乘卓越前线载具时才显示。
 */
public final class ClientVehicleAbilities {

    private static volatile boolean hasActiveDefense;
    private static volatile boolean hasRepairTool;
    private static volatile int activeDefenseCooldownTicks;
    private static volatile int activeDefenseActiveTicks;
    private static volatile int repairCooldownTicks;
    private static volatile int repairActiveTicks;

    private ClientVehicleAbilities() {
    }

    public static void apply(boolean newHasActiveDefense, boolean newHasRepairTool,
                             int newActiveDefenseCooldownTicks, int newActiveDefenseActiveTicks,
                             int newRepairCooldownTicks, int newRepairActiveTicks) {
        hasActiveDefense = newHasActiveDefense;
        hasRepairTool = newHasRepairTool;
        activeDefenseCooldownTicks = Math.max(0, newActiveDefenseCooldownTicks);
        activeDefenseActiveTicks = Math.max(0, newActiveDefenseActiveTicks);
        repairCooldownTicks = Math.max(0, newRepairCooldownTicks);
        repairActiveTicks = Math.max(0, newRepairActiveTicks);
    }

    public static void reset() {
        hasActiveDefense = false;
        hasRepairTool = false;
        activeDefenseCooldownTicks = 0;
        activeDefenseActiveTicks = 0;
        repairCooldownTicks = 0;
        repairActiveTicks = 0;
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        boolean ridingSuperbVehicle = minecraft.player != null
                && ((Object) minecraft.player.getRootVehicle() instanceof VehicleEntity);
        if (!ridingSuperbVehicle) {
            // 下车后 HUD 立刻消失并清除倒计时，下次上车等服务器重新同步当前载具。
            reset();
            return;
        }
        if (activeDefenseCooldownTicks > 0) {
            activeDefenseCooldownTicks--;
        }
        if (activeDefenseActiveTicks > 0) {
            activeDefenseActiveTicks--;
        }
        if (repairCooldownTicks > 0) {
            repairCooldownTicks--;
        }
        if (repairActiveTicks > 0) {
            repairActiveTicks--;
        }
    }

    public static boolean hasAny() {
        return hasActiveDefense || hasRepairTool;
    }

    public static boolean hasActiveDefense() {
        return hasActiveDefense;
    }

    public static boolean hasRepairTool() {
        return hasRepairTool;
    }

    public static int getActiveDefenseCooldownTicks() {
        return activeDefenseCooldownTicks;
    }

    public static int getActiveDefenseActiveTicks() {
        return activeDefenseActiveTicks;
    }

    public static int getRepairCooldownTicks() {
        return repairCooldownTicks;
    }

    public static int getRepairActiveTicks() {
        return repairActiveTicks;
    }
}
