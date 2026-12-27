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

import cn.blockforge.generated.safeimpactmode.client.ClientReveal;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 客户端（仅客户端生效）远距离渲染支持：
 *
 * <p>原版渲染实体时要求实体所在区块已经编译出可视网格
 * （{@code LevelRenderer#isChunkCompiled}）。被标记的目标在客户端渲染距离之外，
 * 对应区块根本没有下发给客户端，因此即使服务端把实体同步过来，原版也会在渲染循环里跳过它。
 * 这里仅对“当前位置上存在已标记且可见的客户端实体”的情况放行该检查，
 * 其它实体和区块完全沿用原版判断。</p>
 */
@Mixin(LevelRenderer.class)
public abstract class LevelRendererVisibilityMixin {

    @Redirect(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;isChunkCompiled(Lnet/minecraft/core/BlockPos;)Z"
            )
    )
    private boolean safeImpactMode$allowMarkedEntityInUncompiledChunk(LevelRenderer renderer, BlockPos pos) {
        return renderer.isChunkCompiled(pos) || ClientReveal.isRevealedEntityAt(pos);
    }

    /**
     * 高亮：仅对渲染循环选择“是否使用发光轮廓缓冲”的那次判断做扩展。
     * 不修改实体的发光同步标志，也不会影响其它地方对发光效果的使用（例如羊的羊毛层）。
     */
    @Redirect(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Minecraft;shouldEntityAppearGlowing(Lnet/minecraft/world/entity/Entity;)Z"
            )
    )
    private boolean safeImpactMode$highlightMarkedTargets(Minecraft minecraft, Entity entity) {
        return minecraft.shouldEntityAppearGlowing(entity) || ClientReveal.isHighlighted(entity);
    }
}
