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

import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeConfig;
import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeManager;
import cn.blockforge.generated.safeimpactmode.strike.VehicleRadarManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 服务端实体追踪扩展：让玩家在超出渲染距离时仍能收到自己标记目标的实体数据包。
 *
 * <p>原版 {@code ChunkMap.TrackedEntity#updatePlayer(ServerPlayer)} 会按
 * {@code min(实体追踪范围, 服务端视距 * 16)} 计算水平追踪半径，超出后就把玩家从
 * {@code seenBy} 中移除并发送“移除实体”数据包。这里只放大该局部半径：
 * 若实体是被当前玩家标记的目标、且与玩家的距离不超过最大可见距离，
 * 就把半径提升到最大可见距离；{@code seenBy} 的增删、配对数据包的发送仍完全交给原版逻辑。
 * 没有被当前玩家标记的实体、超出最大可见距离的标记，行为与原版一致。
 * </p>
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class ChunkMapTrackedEntityMixin {

    @Shadow
    @Final
    private Entity entity;

    @ModifyVariable(
            method = "updatePlayer(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At("STORE"),
            ordinal = 0
    )
    private double safeImpactMode$extendVisibleTrackingRange(double vanillaRange, ServerPlayer player) {
        if (player == this.entity) {
            return vanillaRange;
        }
        // 原版水平范围已经覆盖时无需检查标记 / 雷达结果，避免给普通的近距离实体增加开销。
        double dx = player.getX() - this.entity.getX();
        double dz = player.getZ() - this.entity.getZ();
        if (dx * dx + dz * dz <= vanillaRange * vanillaRange) {
            return vanillaRange;
        }
        double extendedRange = vanillaRange;
        int visibleDistance = RemoteStrikeConfig.effectiveMaxVisibleDistance();
        if (visibleDistance > extendedRange
                && RemoteStrikeManager.isMarkedTargetVisibleTo(player, this.entity, visibleDistance)) {
            extendedRange = visibleDistance;
        }
        // 载具雷达扫描到的实体在有效时间内也只对扫描者本人保持追踪（包括超出渲染距离的）。
        int radarRange = VehicleRadarManager.radarTrackingRangeFor(player, this.entity);
        if (radarRange > extendedRange) {
            extendedRange = radarRange;
        }
        return extendedRange;
    }
}
