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
import com.atsuishio.superbwarfare.tools.CustomExplosion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 卓越前线自定义爆炸 {@code CustomExplosion#explodeBlocks()}：
 * 若来源玩家开启了安全爆破，则整段方块破坏逻辑跳过（包括分层延迟执行的部分）。
 */
@Mixin(value = CustomExplosion.class)
public abstract class CustomExplosionMixin {

    @Inject(method = "explodeBlocks()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void safeImpactMode$cancelExplodeBlocks(CallbackInfo ci) {
        Explosion self = (Explosion) (Object) this;
        Entity source = self.getDirectSourceEntity();
        if (source == null) {
            source = self.getIndirectSourceEntity();
        }
        if (SafeModeData.isExplosionSafe(source)) {
            ci.cancel();
        }
    }
}
