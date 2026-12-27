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
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 卓越前线载具 {@code VehicleEntity#collideBlocks()}：
 * 载具撞毁方块的逻辑全部位于 {@code VehicleMotionUtils.collideBlocks} 中，
 * 若驾驶员 / 乘客开启了安全撞击，则直接跳过。
 */
@Mixin(value = VehicleEntity.class)
public abstract class VehicleEntityMixin {

    @Inject(method = "collideBlocks()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void safeImpactMode$cancelCollideBlocks(CallbackInfo ci) {
        if (SafeModeData.isImpactSafe((Entity) (Object) this)) {
            ci.cancel();
        }
    }
}
