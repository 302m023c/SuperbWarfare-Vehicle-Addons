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
package cn.blockforge.generated.safeimpactmode.strike;

/**
 * 载具雷达的三种模式。
 */
public enum VehicleRadarMode {
    /** 雷达关闭，不扫描、不保留扫描结果。 */
    OFF,
    /** 被动模式：自动按固定间隔扫描。 */
    PASSIVE,
    /** 主动模式：由玩家按键触发扫描，并有冷却时间。 */
    ACTIVE;

    public static VehicleRadarMode fromOrdinal(int ordinal) {
        VehicleRadarMode[] values = values();
        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : OFF;
    }
}
