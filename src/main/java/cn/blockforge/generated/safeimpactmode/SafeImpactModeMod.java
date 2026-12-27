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
package cn.blockforge.generated.safeimpactmode;

import cn.blockforge.generated.safeimpactmode.addon.VehicleAddons;
import cn.blockforge.generated.safeimpactmode.client.HudDisplayConfig;
import cn.blockforge.generated.safeimpactmode.network.SafeModeNetwork;
import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

/**
 * 安全模式附属（卓越前线）主类。
 *
 * <p>本模组为每位玩家提供独立的安全模式开关：
 * <ul>
 *     <li>安全爆破：该玩家造成的爆炸（含卓越前线的额外爆破、穿甲破坏等）不破坏方块；</li>
 *     <li>安全撞击：该玩家乘坐 / 控制的载具撞击方块时不会撞毁方块；</li>
 *     <li>安全子弹：该玩家发射的子弹命中方块时不会破坏方块。</li>
 * </ul>
 * 安全模式的优先级低于卓越前线的服务端配置：服务端配置未开启对应破坏时，
 * 即使关闭安全模式也不会造成破坏。
 */
@Mod(SafeImpactModeMod.MOD_ID)
public final class SafeImpactModeMod {

    /** 新的英文注册名（mod id）：卓越前线:载具组件 / Superb Warfare: Vehicle Addons。 */
    public static final String MOD_ID = "superbwarfare_vehicle_addons";

    public SafeImpactModeMod() {
        SafeModeNetwork.register();
        RemoteStrikeConfig.register();
        VehicleAddons.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, HudDisplayConfig.SPEC,
                "superbwarfare_vehicle_addons-client.toml");
    }
}
