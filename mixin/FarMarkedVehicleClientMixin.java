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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 载具专用的客户端保护（高优先级 mixin）。
 *
 * <p>卓越前线的 {@code VehicleEntity#baseTick()} 在客户端也会执行重力、碰撞和引擎预测
 * （{@code deltaMovement += -gravity}、{@code Entity#move(MoverType.SELF, ...)}）。
 * 这对正在驾驶的近处载具是正常的客户端预测；但渲染距离外的标记载具，其客户端区块
 * （真实方块数据）并没有下发（Distant Horizons / Embeddium 不会改变这一点），
 * 一旦这个 tick 被执行，碰撞只能读到空气，载具就会被预测成持续下坠、直到从视野里消失。</p>
 *
 * <p>正常情况下 r5 的 {@code MarkedEntityInterpolationMixin} 已经不让未加载区块的标记实体进入
 * 原版 tick 列表。但为了确保任何来源的 tick 都不会让载具在没有区块时执行客户端物理，
 * 这里在 {@code baseTick} 的最前面再拦一次：只在「客户端 + 本地玩家已标记 + 该实体区块
 * 未加载」时取消完整的 {@code baseTick}，并只消费服务端通过 {@code lerpTo} 写入的插值目标
 * （{@code handleClientSync()}），不执行重力、碰撞、引擎、动画等任何 tick 逻辑。
 * 区块已加载（原版能正常 tick）的载具完全不受影响。</p>
 */
@Mixin(value = VehicleEntity.class, priority = 1200)
public abstract class FarMarkedVehicleClientMixin {

    private static final Logger SAFE_IMPACT_LOGGER = LoggerFactory.getLogger("safe_impact_mode");
    private static int safeImpactMode$suppressedTicks;

    // SBW 的 VehicleEntity 重写了原版 baseTick，生产 jar 中该方法名为 SRG 名 m_6075_()；
    // 这里直接按生产名注入（remap = false），因为 SBW 类不在 Minecraft 的映射表里。
    @Inject(method = "m_6075_()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void safeImpactMode$skipClientPredictionWithoutChunk(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (!self.level().isClientSide || !ClientReveal.isRevealedTarget(self)) {
            return;
        }
        ChunkPos pos = self.chunkPosition();
        if (self.level().getChunkSource().getChunkNow(pos.x, pos.z) != null) {
            // 客户端区块已加载，使用原版（含 SBW 自身的客户端预测）tick。
            return;
        }
        // 客户端区块未加载：只消费服务端 lerpTo 写入的目标，不执行物理预测。
        VehicleEntity vehicle = (VehicleEntity) (Object) this;
        vehicle.handleClientSync();
        self.setOldPosAndRot();
        if (++safeImpactMode$suppressedTicks % 20 == 1) {
            SAFE_IMPACT_LOGGER.info("[safe_impact_mode] vehicle baseTick suppressed in unloaded client chunk: "
                            + "id={} pos=({}, {}, {}) onGround={} delta={}",
                    self.getId(), self.getX(), self.getY(), self.getZ(), self.onGround(), self.getDeltaMovement());
        }
        ci.cancel();
    }
}
