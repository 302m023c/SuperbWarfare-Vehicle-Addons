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
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.world.level.entity.EntityTickList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户端（仅客户端生效）：为渲染距离外的已标记实体更新位置插值基准，但**不再在这里完整 tick 它们**。
 *
 * <p>背景：渲染距离外的标记实体在服务端仍然加载并同步，但对应区块没有下发给客户端，
 * 其实体区段是 TRACKED 而不是 TICKING，因此不在 {@code ClientLevel.tickingEntities} 中，
 * 原版也不会调用 {@code tick()} 更新 {@code xOld/yOld/zOld}。</p>
 *
 * <p>之前（r3）在这里补调了 {@code tickNonPassenger}，结果卓越前线的载具
 * （{@code VehicleEntity#baseTick}）会在客户端也执行重力与碰撞预测；而客户端没有
 * 该区块的真实方块数据（Distant Horizons 只有 LOD 地形，不是可碰撞的真实区块），
 * 碰撞检测读到空气，于是载具被客户端预测为持续下坠 / 穿过地面，随后在视觉上消失。
 * 现在这里只调用 {@code setOldPosAndRot()} 更新插值基准：实体的位置完全来自服务端同步，
 * 不执行任何实体 tick 逻辑，也就不会在客户端误触发物理。客户端区块已加载、
 * 已在原版 tick 列表里的实体则继续由原版正常 tick。</p>
 */
@Mixin(ClientLevel.class)
public abstract class MarkedEntityInterpolationMixin {

    private static final Logger SAFE_IMPACT_LOGGER = LoggerFactory.getLogger("safe_impact_mode");
    private static int safeImpactMode$vehicleTraceTicks;

    @Shadow
    @Final
    EntityTickList tickingEntities;

    @Inject(method = "tickEntities", at = @At("TAIL"))
    private void safeImpactMode$syncFarMarkedInterpolation(CallbackInfo ci) {
        if (!ClientReveal.hasAnyRevealed()) {
            return;
        }
        ClientLevel level = (ClientLevel) (Object) this;
        List<Entity> pending = null;
        for (Entity entity : level.entitiesForRendering()) {
            if (entity.isRemoved()) {
                continue;
            }
            if (!ClientReveal.isRevealedTarget(entity)) {
                continue;
            }
            if (this.tickingEntities.contains(entity)) {
                continue;
            }
            if (pending == null) {
                pending = new ArrayList<>();
            }
            pending.add(entity);
        }
        if (pending == null) {
            return;
        }
        for (Entity entity : pending) {
            if (!entity.isRemoved() && !this.tickingEntities.contains(entity)) {
                // 仅同步插值起点，让服务端下发的坐标直接参与本帧渲染；不调用 tick()。
                if ((Object) entity instanceof VehicleEntity vehicle) {
                    // SBW 载具重写了 lerpTo：服务端坐标先存到 xO/yO/zO，由 handleClientSync 逐帧靠近。
                    // 不 tick 时由我们只调用这段「消费服务端目标」的逻辑，绝不执行物理预测。
                    vehicle.handleClientSync();
                    if (++safeImpactMode$vehicleTraceTicks % 20 == 1) {
                        ChunkPos chunk = entity.chunkPosition();
                        SAFE_IMPACT_LOGGER.info("[safe_impact_mode] far marked vehicle interpolation-only: "
                                        + "id={} pos=({}, {}, {}) onGround={} clientChunkLoaded={}",
                                entity.getId(), entity.getX(), entity.getY(), entity.getZ(), entity.onGround(),
                                level.getChunkSource().getChunkNow(chunk.x, chunk.z) != null);
                    }
                }
                entity.setOldPosAndRot();
            }
        }
    }
}
