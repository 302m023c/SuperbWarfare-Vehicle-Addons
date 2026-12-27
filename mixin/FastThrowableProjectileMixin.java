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
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 卓越前线投掷物 / 炮弹的额外方块破坏（火焰、爆炸、穿甲等）：
 * 来源玩家开启安全爆破时跳过 {@code level.destroyBlock(pos, true)}。
 */
@Mixin(value = FastThrowableProjectile.class)
public abstract class FastThrowableProjectileMixin {

    @Redirect(
            method = "destroyBlock(Lnet/minecraft/world/phys/BlockHitResult;)V",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;destroyBlock(Lnet/minecraft/core/BlockPos;Z)Z",
                    remap = true
            )
    )
    private boolean safeImpactMode$redirectDestroyBlock(Level level, BlockPos pos, boolean drop) {
        if (SafeModeData.isExplosionSafe((Entity) (Object) this)) {
            return false;
        }
        return level.destroyBlock(pos, drop);
    }
}
