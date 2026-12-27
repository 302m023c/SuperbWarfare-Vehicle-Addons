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
package cn.blockforge.generated.safeimpactmode.strike;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.entity.PartEntity;

/**
 * 与具体载具模组无关的「自身载具」关系判断。
 */
public final class VehicleRelations {

    private VehicleRelations() {
    }

    /**
     * 判断 {@code entity} 是否属于 {@code player} 当前骑乘的载具：自身载具、载具链上
     * 任意一级、与玩家同根载具的乘员/座位/零件实体，以及 Forge 多方块载具的 PartEntity。
     * 未骑乘时返回 false。
     */
    public static boolean isOwnVehicleRelated(Entity player, Entity entity) {
        Entity root = player.getRootVehicle();
        if (root == player) {
            return false;
        }
        if (entity == root) {
            return true;
        }
        if (entity.getRootVehicle() == root) {
            return true;
        }
        if (root.isMultipartEntity()) {
            PartEntity<?>[] parts = root.getParts();
            if (parts != null) {
                for (PartEntity<?> part : parts) {
                    if (part == entity) {
                        return true;
                    }
                }
            }
        }
        if (entity instanceof PartEntity<?> part) {
            Entity parent = part.getParent();
            while (parent != null) {
                if (parent == root || parent.getRootVehicle() == root) {
                    return true;
                }
                parent = parent.getVehicle();
            }
        }
        return false;
    }
}
