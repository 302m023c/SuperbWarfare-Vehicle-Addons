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

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;

/**
 * 客户端「当前需要无视渲染距离显示并高亮」的统一判定：
 * 既包括玩家自己的标记目标，也包括本玩家载具雷达当前扫描到的实体。
 */
public final class ClientReveal {

    private ClientReveal() {
    }

    public static boolean hasAnyRevealed() {
        return ClientMarks.hasMarks() || ClientRadar.hasContacts();
    }

    /**
     * 该实体是否应当被强制渲染（标记的可见目标，或雷达当前扫描结果）。
     * 标记目标仍受最大可见距离约束；雷达结果由服务端扫描范围与有效期控制。
     */
    public static boolean isRevealedTarget(Entity entity) {
        return ClientMarks.isMarkedVisibleTarget(entity) || ClientRadar.isRevealedTarget(entity);
    }

    /** 是否应使用原版发光轮廓高亮（标记高亮或雷达扫描高亮）。 */
    public static boolean isHighlighted(Entity entity) {
        return ClientMarks.isHighlightedTarget(entity) || ClientRadar.isHighlightedTarget(entity);
    }

    /**
     * 位置 {@code pos} 上是否存在需要强制渲染的客户端实体。
     * 用于绕过原版「区块未编译」的渲染检查。
     */
    public static boolean isRevealedEntityAt(BlockPos pos) {
        if (!hasAnyRevealed()) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            return false;
        }
        for (Entity entity : level.entitiesForRendering()) {
            if (entity.blockPosition().equals(pos) && isRevealedTarget(entity)) {
                return true;
            }
        }
        return false;
    }
}
