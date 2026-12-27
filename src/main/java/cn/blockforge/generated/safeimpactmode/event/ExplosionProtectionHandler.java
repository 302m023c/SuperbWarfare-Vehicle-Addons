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
package cn.blockforge.generated.safeimpactmode.event;

import cn.blockforge.generated.safeimpactmode.SafeImpactModeMod;
import cn.blockforge.generated.safeimpactmode.SafeModeData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 处理原版 {@code Level#explode} 系列爆炸（卓越前线的部分武器也会调用它）。
 * 当爆炸来源对应的玩家开启了安全爆破时，清空受影响的方块列表，
 * 从而只造成伤害与粒子、不破坏方块。
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID)
public final class ExplosionProtectionHandler {

    private ExplosionProtectionHandler() {
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        Explosion explosion = event.getExplosion();
        Entity source = explosion.getDirectSourceEntity();
        if (source == null) {
            source = explosion.getIndirectSourceEntity();
        }
        if (SafeModeData.isExplosionSafe(source)) {
            event.getAffectedBlocks().clear();
        }
    }
}
