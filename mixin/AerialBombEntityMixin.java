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
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.stream.Stream;

/**
 * 空投炸弹命中实体 / 方块后的范围破坏：
 * 范围破坏写在 {@code BlockPos.betweenClosedStream(aabb).forEach { ... }} 的 lambda 里，
 * 直接拦下这个流（返回空流）即可让整个破坏循环不执行。
 */
@Mixin(value = AerialBombEntity.class)
public abstract class AerialBombEntityMixin {

    @Redirect(
            method = "afterHitEntity",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/BlockPos;betweenClosedStream(Lnet/minecraft/world/phys/AABB;)Ljava/util/stream/Stream;",
                    remap = true
            )
    )
    private Stream<BlockPos> safeImpactMode$skipBlockLoopOnEntity(AABB aabb) {
        if (SafeModeData.isExplosionSafe((Entity) (Object) this)) {
            return Stream.empty();
        }
        return BlockPos.betweenClosedStream(aabb);
    }

    @Redirect(
            method = "afterHitBlock",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/core/BlockPos;betweenClosedStream(Lnet/minecraft/world/phys/AABB;)Ljava/util/stream/Stream;",
                    remap = true
            )
    )
    private Stream<BlockPos> safeImpactMode$skipBlockLoopOnBlock(AABB aabb) {
        if (SafeModeData.isExplosionSafe((Entity) (Object) this)) {
            return Stream.empty();
        }
        return BlockPos.betweenClosedStream(aabb);
    }
}
