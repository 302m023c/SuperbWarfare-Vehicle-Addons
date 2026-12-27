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
package cn.blockforge.generated.safeimpactmode.mixin;

import cn.blockforge.generated.safeimpactmode.SafeModeData;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 中型火箭弹穿甲破坏方块：来源玩家开启安全爆破则跳过。 */
@Mixin(value = MediumRocketEntity.class)
public abstract class MediumRocketEntityMixin {

    @Redirect(
            method = "afterHitBlock",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z",
                    remap = true
            )
    )
    private boolean safeImpactMode$redirectDestroyBlock(ServerLevel level, BlockPos pos, boolean drop) {
        if (SafeModeData.isExplosionSafe((Entity) (Object) this)) {
            return false;
        }
        return level.destroyBlock(pos, drop);
    }
}
