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

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

import javax.annotation.Nullable;
import java.lang.reflect.Method;

/**
 * 安全模式数据的读写与“找到造成破坏的玩家”这一解析逻辑。
 *
 * <p>数据存储在玩家持久化 NBT 的 {@code PlayerPersisted} 子标签中，
 * 这样玩家重生后设置也会保留（原版会在重生时复制该标签）。
 */
public final class SafeModeData {

    private static final String PERSISTED_KEY = "PlayerPersisted";
    private static final String KEY_EXPLOSION = "SafeModeExplosion";
    private static final String KEY_IMPACT = "SafeModeImpact";
    private static final String KEY_BULLET = "SafeModeBullet";

    private SafeModeData() {
    }

    private static CompoundTag safeTag(Player player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted;
        if (root.contains(PERSISTED_KEY, Tag.TAG_COMPOUND)) {
            persisted = root.getCompound(PERSISTED_KEY);
        } else {
            persisted = new CompoundTag();
            root.put(PERSISTED_KEY, persisted);
        }
        return persisted;
    }

    public static boolean isExplosionSafe(Player player) {
        return safeTag(player).getBoolean(KEY_EXPLOSION);
    }

    public static boolean isImpactSafe(Player player) {
        return safeTag(player).getBoolean(KEY_IMPACT);
    }

    public static boolean isBulletSafe(Player player) {
        return safeTag(player).getBoolean(KEY_BULLET);
    }

    public static boolean isSafe(Player player, SafeModeType type) {
        return switch (type) {
            case EXPLOSION -> isExplosionSafe(player);
            case IMPACT -> isImpactSafe(player);
            case BULLET -> isBulletSafe(player);
        };
    }

    public static void set(Player player, SafeModeType type, boolean value) {
        CompoundTag tag = safeTag(player);
        switch (type) {
            case EXPLOSION -> tag.putBoolean(KEY_EXPLOSION, value);
            case IMPACT -> tag.putBoolean(KEY_IMPACT, value);
            case BULLET -> tag.putBoolean(KEY_BULLET, value);
        }
    }

    /** 一次性写入三项开关（来自客户端菜单或命令）。 */
    public static void apply(Player player, boolean explosion, boolean impact, boolean bullet) {
        CompoundTag tag = safeTag(player);
        tag.putBoolean(KEY_EXPLOSION, explosion);
        tag.putBoolean(KEY_IMPACT, impact);
        tag.putBoolean(KEY_BULLET, bullet);
    }

    /** 判断爆炸来源对应的玩家是否开启了安全爆破；找不到玩家时返回 false（不阻止）。 */
    public static boolean isExplosionSafe(@Nullable Entity source) {
        Player player = resolvePlayer(source);
        return player != null && isExplosionSafe(player);
    }

    /** 判断载具 / 乘客对应的玩家是否开启了安全撞击。 */
    public static boolean isImpactSafe(@Nullable Entity source) {
        Player player = resolvePlayer(source);
        return player != null && isImpactSafe(player);
    }

    /** 判断子弹 / 发射者对应的玩家是否开启了安全子弹。 */
    public static boolean isBulletSafe(@Nullable Entity source) {
        Player player = resolvePlayer(source);
        return player != null && isBulletSafe(player);
    }

    /**
     * 从任意实体（玩家、子弹、载具、乘客、宠物等）向上追溯出真正“所属”的玩家。
     * 找不到时返回 {@code null}。
     */
    @Nullable
    public static Player resolvePlayer(@Nullable Entity entity) {
        Entity current = entity;
        for (int depth = 0; current != null && depth < 8; depth++) {
            if (current instanceof Player player) {
                return player;
            }

            Entity next = null;

            // 1. 弹射物的发射者
            if (current instanceof Projectile projectile) {
                next = projectile.getOwner();
            }

            // 2. 载具的操控者 / 首个乘客
            if (next == null) {
                next = current.getControllingPassenger();
            }
            if (next == null) {
                next = current.getFirstPassenger();
            }

            // 3. 卓越前线载具记录的“最后驾驶员”（通过反射读取，避免编译期依赖）
            if (next == null) {
                next = findLastDriver(current);
            }

            // 4. 可拥有实体的主人（宠物、部分模组实体）
            if (next == null && current instanceof OwnableEntity ownable) {
                next = ownable.getOwner();
            }

            if (next == null || next == current) {
                return null;
            }
            current = next;
        }
        return null;
    }

    @Nullable
    private static Entity findLastDriver(Entity entity) {
        try {
            Method method = entity.getClass().getMethod("getLastDriver");
            Object result = method.invoke(entity);
            return result instanceof Entity e ? e : null;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }
}
