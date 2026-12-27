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
import com.atsuishio.superbwarfare.event.CustomEventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 卓越前线子弹命中方块事件 {@code CustomEventHandler#onProjectileHitBlock}：
 * 两处 {@code level.destroyBlock(pos, false, owner)} 分别对应普通子弹与霰弹，
 * 当发射者开启了安全子弹时，跳过方块破坏。
 */
@Mixin(value = CustomEventHandler.class)
public abstract class CustomEventHandlerMixin {

    @Redirect(
            method = "onProjectileHitBlock",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;)Z",
                    ordinal = 0,
                    remap = true
            )
    )
    private boolean safeImpactMode$redirectBulletDestroy(Level level, BlockPos pos, boolean drop, Entity owner) {
        if (SafeModeData.isBulletSafe(owner)) {
            return false;
        }
        return level.destroyBlock(pos, drop, owner);
    }

    @Redirect(
            method = "onProjectileHitBlock",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;)Z",
                    ordinal = 1,
                    remap = true
            )
    )
    private boolean safeImpactMode$redirectGrapeshotDestroy(Level level, BlockPos pos, boolean drop, Entity owner) {
        if (SafeModeData.isBulletSafe(owner)) {
            return false;
        }
        return level.destroyBlock(pos, drop, owner);
    }
}
