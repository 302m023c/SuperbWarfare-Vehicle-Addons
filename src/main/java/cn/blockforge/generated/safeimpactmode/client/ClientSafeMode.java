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

import cn.blockforge.generated.safeimpactmode.SafeModeType;
import cn.blockforge.generated.safeimpactmode.network.RequestSafeModeMessage;
import cn.blockforge.generated.safeimpactmode.network.SafeModeNetwork;
import cn.blockforge.generated.safeimpactmode.network.SetSafeModeMessage;

/**
 * 客户端缓存的安全模式开关，用于界面显示；真正的权威数据保存在服务端玩家数据中。
 */
public final class ClientSafeMode {

    private static boolean explosion;
    private static boolean impact;
    private static boolean bullet;

    private ClientSafeMode() {
    }

    public static void set(boolean explosionValue, boolean impactValue, boolean bulletValue) {
        explosion = explosionValue;
        impact = impactValue;
        bullet = bulletValue;
    }

    public static boolean get(SafeModeType type) {
        return switch (type) {
            case EXPLOSION -> explosion;
            case IMPACT -> impact;
            case BULLET -> bullet;
        };
    }

    public static void toggle(SafeModeType type) {
        switch (type) {
            case EXPLOSION -> explosion = !explosion;
            case IMPACT -> impact = !impact;
            case BULLET -> bullet = !bullet;
        }
        send();
    }

    public static void setAll(boolean value) {
        explosion = value;
        impact = value;
        bullet = value;
        send();
    }

    public static void requestSync() {
        SafeModeNetwork.sendToServer(new RequestSafeModeMessage());
    }

    private static void send() {
        SafeModeNetwork.sendToServer(new SetSafeModeMessage(explosion, impact, bullet));
    }
}
