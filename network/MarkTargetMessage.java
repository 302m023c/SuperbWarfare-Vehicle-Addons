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

import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端 → 服务器：玩家按下标记 / 取消标记键时，把视线选中的实体 id 发到服务端。
 */
public final class MarkTargetMessage {

    private final int entityId;
    private final boolean mark;

    public MarkTargetMessage(int entityId, boolean mark) {
        this.entityId = entityId;
        this.mark = mark;
    }

    public int getEntityId() {
        return entityId;
    }

    public boolean isMark() {
        return mark;
    }

    public static void encode(MarkTargetMessage message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.entityId);
        buf.writeBoolean(message.mark);
    }

    public static MarkTargetMessage decode(FriendlyByteBuf buf) {
        return new MarkTargetMessage(buf.readVarInt(), buf.readBoolean());
    }

    public static void handle(MarkTargetMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            ServerLevel level = player.serverLevel();
            Entity target = level.getEntityOrPart(message.entityId);
            if (message.mark) {
                RemoteStrikeManager.markTarget(player, target);
            } else {
                RemoteStrikeManager.unmarkTarget(player, target);
            }
        });
        context.setPacketHandled(true);
    }
}
