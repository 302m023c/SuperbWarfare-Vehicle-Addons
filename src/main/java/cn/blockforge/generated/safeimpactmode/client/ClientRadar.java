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

import cn.blockforge.generated.safeimpactmode.network.SyncRadarMessage;
import cn.blockforge.generated.safeimpactmode.strike.VehicleRadarMode;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 客户端保存的载具雷达状态（模式、倒计时、扫描结果 UUID 及剩余有效时间）。
 *
 * <p>服务端是权威：扫描结果到期、关闭雷达或离开载具时服务端都会同步更新；
 * 客户端本地倒计时只用于高亮 / 可见判定和 HUD 平滑显示。</p>
 */
public final class ClientRadar {

    private static volatile VehicleRadarMode mode = VehicleRadarMode.OFF;
    private static volatile int cooldownTicks;
    private static volatile int nextPassiveTicks = -1;
    private static volatile Map<UUID, Long> contacts = Collections.emptyMap();
    private static long clientTicks;

    private ClientRadar() {
    }

    public static void apply(VehicleRadarMode newMode, int newCooldownTicks, int newNextPassiveTicks,
                             List<SyncRadarMessage.Contact> newContacts) {
        mode = newMode == null ? VehicleRadarMode.OFF : newMode;
        cooldownTicks = Math.max(0, newCooldownTicks);
        nextPassiveTicks = newNextPassiveTicks;
        if (newContacts == null || newContacts.isEmpty()) {
            contacts = Collections.emptyMap();
            return;
        }
        Map<UUID, Long> next = new HashMap<>(Math.max(4, newContacts.size() * 2));
        for (SyncRadarMessage.Contact contact : newContacts) {
            next.put(contact.entityId, clientTicks + contact.remainingTicks);
        }
        contacts = next;
    }

    public static void reset() {
        mode = VehicleRadarMode.OFF;
        cooldownTicks = 0;
        nextPassiveTicks = -1;
        contacts = Collections.emptyMap();
    }

    /** 每个客户端 tick 调用：推进本地倒计时并清理已过期的高亮条目。 */
    public static void tick() {
        clientTicks++;
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }
        if (nextPassiveTicks > 0) {
            nextPassiveTicks--;
        }
        Map<UUID, Long> current = contacts;
        if (!current.isEmpty()) {
            boolean hasExpired = false;
            for (long expiresAt : current.values()) {
                if (expiresAt <= clientTicks) {
                    hasExpired = true;
                    break;
                }
            }
            if (hasExpired) {
                Map<UUID, Long> remaining = new HashMap<>(Math.max(4, current.size() * 2));
                for (Map.Entry<UUID, Long> entry : current.entrySet()) {
                    if (entry.getValue() > clientTicks) {
                        remaining.put(entry.getKey(), entry.getValue());
                    }
                }
                contacts = remaining;
            }
        }
    }

    public static VehicleRadarMode getMode() {
        return mode;
    }

    public static boolean isActive() {
        return mode != VehicleRadarMode.OFF;
    }

    public static int getCooldownTicks() {
        return cooldownTicks;
    }

    /** 被动模式下距离下次自动扫描的 tick；非被动模式为 -1。 */
    public static int getNextPassiveTicks() {
        return nextPassiveTicks;
    }

    public static int getContactCount() {
        return contacts.size();
    }

    public static boolean hasContacts() {
        return !contacts.isEmpty();
    }

    /**
     * 该客户端实体是否当前被本玩家的雷达扫描到（在有效时间内）。
     * 返回 true 的实体应当无视渲染距离 / 区块编译状态显示，并获得发光轮廓高亮。
     */
    public static boolean isRevealedTarget(Entity entity) {
        if (entity == null) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || entity.level() != minecraft.level) {
            return false;
        }
        Long expiresAt = contacts.get(entity.getUUID());
        return expiresAt != null && expiresAt > clientTicks;
    }

    public static boolean isHighlightedTarget(Entity entity) {
        return isRevealedTarget(entity);
    }
}
