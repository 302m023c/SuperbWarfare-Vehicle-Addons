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
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 客户端（仅客户端生效）远距离渲染支持：
 *
 * <p>原版 {@code EntityRenderer#shouldRender} 会调用
 * {@code Entity#shouldRenderAtSqrDistance}，不同实体有不同的渲染剔除距离
 * （普通生物约 64~128 格，箭矢 / 盔甲架 / 物品展示框更近），超出后模型不会绘制。
 * 对被本地玩家标记且在最大可见距离内的实体，这里跳过这段距离剔除，
 * 只保留视锥（frustum）剔除——不朝向目标时仍然不绘制。</p>
 *
 * <p>同时，原版实体着色器会在 FogStart~FogEnd 之间把模型逐渐染成雾色，完全超出 FogEnd
 * 后等同于不可见。绘制被标记目标前把本帧的雾起点推到最大值，让实体批次不被雾遮住
 * （每帧开始时原版会重新设置地形雾，这里不需要恢复）。</p>
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererVisibilityMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void safeImpactMode$renderMarkedTargetsBeyondDistance(
            Entity entity, Frustum frustum, double camX, double camY, double camZ,
            CallbackInfoReturnable<Boolean> cir) {
        if (!ClientReveal.isRevealedTarget(entity)) {
            return;
        }
        float fogStart = RenderSystem.getShaderFogStart();
        double dx = entity.getX() - camX;
        double dy = entity.getY() - camY;
        double dz = entity.getZ() - camZ;
        if (fogStart < Float.MAX_VALUE && (double) fogStart * (double) fogStart < dx * dx + dy * dy + dz * dz) {
            // 目标处在雾带里（或更远）：本帧实体批次不再被雾吞掉。
            RenderSystem.setShaderFogStart(Float.MAX_VALUE);
        }
        if (entity.noCulling) {
            cir.setReturnValue(true);
            return;
        }
        AABB aabb = entity.getBoundingBoxForCulling().inflate(0.5D);
        if (aabb.hasNaN() || aabb.getSize() == 0.0D) {
            aabb = new AABB(entity.getX() - 2.0D, entity.getY() - 2.0D, entity.getZ() - 2.0D,
                    entity.getX() + 2.0D, entity.getY() + 2.0D, entity.getZ() + 2.0D);
        }
        cir.setReturnValue(frustum.isVisible(aabb));
    }
}
