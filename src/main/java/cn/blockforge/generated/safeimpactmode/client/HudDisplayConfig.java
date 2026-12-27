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
package cn.blockforge.generated.safeimpactmode.client;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 客户端 HUD 显示配置（config/superbwarfare_vehicle_addons-client.toml）。
 * 同时作用于标记信息、载具雷达、主动防御/维修工具冷却这一整块左上角信息 HUD。
 * 可通过游戏内“HUD 显示设置”界面或直接编辑客户端配置文件调整。
 */
public final class HudDisplayConfig {

    public static final int DEFAULT_X = 6;
    public static final int DEFAULT_Y = 6;
    public static final double DEFAULT_SCALE = 1.0D;
    public static final int MIN_POSITION = 0;
    public static final int MAX_POSITION = 2000;
    public static final double MIN_SCALE = 0.5D;
    public static final double MAX_SCALE = 3.0D;

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue HUD_X;
    public static final ForgeConfigSpec.IntValue HUD_Y;
    public static final ForgeConfigSpec.DoubleValue HUD_SCALE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("HUD display settings (client-side) / 客户端 HUD 显示设置").push("hud");
        HUD_X = builder
                .comment("Horizontal position (GUI-scaled pixels) of the marks / radar / active defense / repair information HUD.",
                        "标记信息、载具雷达、主防/维修冷却整块 HUD 的 X 位置（GUI 缩放后的像素）。")
                .defineInRange("x", DEFAULT_X, MIN_POSITION, MAX_POSITION);
        HUD_Y = builder
                .comment("Vertical position (GUI-scaled pixels) of the marks / radar / active defense / repair information HUD.",
                        "标记信息、载具雷达、主防/维修冷却整块 HUD 的 Y 位置（GUI 缩放后的像素）。")
                .defineInRange("y", DEFAULT_Y, MIN_POSITION, MAX_POSITION);
        HUD_SCALE = builder
                .comment("Font/UI scale of the whole information HUD. 1.0 = normal size; valid range 0.5 - 3.0.",
                        "整块信息 HUD 的字号缩放（同时缩放文字、行高和背景）；默认 1.0，可调 0.5–3.0。")
                .defineInRange("scale", DEFAULT_SCALE, MIN_SCALE, MAX_SCALE);
        builder.pop();
        SPEC = builder.build();
    }

    private HudDisplayConfig() {
    }

    public static int x() {
        return HUD_X.get();
    }

    public static int y() {
        return HUD_Y.get();
    }

    public static double scale() {
        return HUD_SCALE.get();
    }

    public static void apply(int x, int y, double scale) {
        HUD_X.set(x);
        HUD_Y.set(y);
        HUD_SCALE.set(scale);
        SPEC.save();
    }

    public static void resetDefaults() {
        apply(DEFAULT_X, DEFAULT_Y, DEFAULT_SCALE);
    }
}
