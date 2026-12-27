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

import net.minecraft.network.chat.Component;

/**
 * 三种细分安全模式。
 */
public enum SafeModeType {

    EXPLOSION("explosion", "safe_impact_mode.type.explosion"),
    IMPACT("impact", "safe_impact_mode.type.impact"),
    BULLET("bullet", "safe_impact_mode.type.bullet");

    private final String id;
    private final String translationKey;

    SafeModeType(String id, String translationKey) {
        this.id = id;
        this.translationKey = translationKey;
    }

    /** 命令 / 配置中使用的英文标识，如 {@code explosion}。 */
    public String getId() {
        return id;
    }

    public String getTranslationKey() {
        return translationKey;
    }

    public Component getDisplayName() {
        return Component.translatable(translationKey);
    }

    public static SafeModeType byId(String id) {
        for (SafeModeType type : values()) {
            if (type.id.equalsIgnoreCase(id)) {
                return type;
            }
        }
        return null;
    }
}
