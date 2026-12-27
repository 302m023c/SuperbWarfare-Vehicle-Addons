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
package cn.blockforge.generated.safeimpactmode.network;

import cn.blockforge.generated.safeimpactmode.client.ClientRadar;
import cn.blockforge.generated.safeimpactmode.strike.VehicleRadarMode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * 服务器 → 客户端：同步载具雷达模式、倒计时以及当前扫描结果（UUID + 剩余有效 tick）。
 */
public final class SyncRadarMessage {

    private final VehicleRadarMode mode;
    private final int cooldownTicks;
    private final int nextPassiveTicks;
    private final List<Contact> contacts;

    public SyncRadarMessage(VehicleRadarMode mode, int cooldownTicks, int nextPassiveTicks,
                            List<Contact> contacts) {
        this.mode = mode == null ? VehicleRadarMode.OFF : mode;
        this.cooldownTicks = Math.max(0, cooldownTicks);
        this.nextPassiveTicks = nextPassiveTicks;
        this.contacts = contacts == null ? Collections.emptyList() : contacts;
    }

    public VehicleRadarMode getMode() {
        return mode;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    public int getNextPassiveTicks() {
        return nextPassiveTicks;
    }

    public List<Contact> getContacts() {
        return contacts;
    }

    public static void encode(SyncRadarMessage message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.mode.ordinal());
        buf.writeVarInt(message.cooldownTicks);
        buf.writeVarInt(message.nextPassiveTicks);
        buf.writeVarInt(message.contacts.size());
        for (Contact contact : message.contacts) {
            buf.writeUUID(contact.entityId);
            buf.writeVarInt(contact.remainingTicks);
        }
    }

    public static SyncRadarMessage decode(FriendlyByteBuf buf) {
        VehicleRadarMode mode = VehicleRadarMode.fromOrdinal(buf.readVarInt());
        int cooldown = buf.readVarInt();
        int nextPassive = buf.readVarInt();
        int size = buf.readVarInt();
        List<Contact> contacts = new ArrayList<>(Math.min(size, 4096));
        for (int i = 0; i < size; i++) {
            UUID entityId = buf.readUUID();
            int remaining = buf.readVarInt();
            contacts.add(new Contact(entityId, remaining));
        }
        return new SyncRadarMessage(mode, cooldown, nextPassive, contacts);
    }

    public static void handle(SyncRadarMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientRadar.apply(message.mode, message.cooldownTicks,
                        message.nextPassiveTicks, message.contacts)));
        context.setPacketHandled(true);
    }

    /** 一个被雷达扫描到的实体：UUID 与从收到本消息起剩余可见/高亮 tick。 */
    public static final class Contact {
        public final UUID entityId;
        public final int remainingTicks;

        public Contact(UUID entityId, int remainingTicks) {
            this.entityId = entityId;
            this.remainingTicks = Math.max(1, remainingTicks);
        }
    }
}
