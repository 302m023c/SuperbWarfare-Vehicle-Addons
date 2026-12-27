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

import cn.blockforge.generated.safeimpactmode.SafeModeData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端 → 服务器：玩家在菜单里修改了安全模式开关，上传完整的三个布尔值。
 */
public final class SetSafeModeMessage {

    private final boolean explosion;
    private final boolean impact;
    private final boolean bullet;

    public SetSafeModeMessage(boolean explosion, boolean impact, boolean bullet) {
        this.explosion = explosion;
        this.impact = impact;
        this.bullet = bullet;
    }

    public boolean isExplosion() {
        return explosion;
    }

    public boolean isImpact() {
        return impact;
    }

    public boolean isBullet() {
        return bullet;
    }

    public static void encode(SetSafeModeMessage message, FriendlyByteBuf buf) {
        buf.writeBoolean(message.explosion);
        buf.writeBoolean(message.impact);
        buf.writeBoolean(message.bullet);
    }

    public static SetSafeModeMessage decode(FriendlyByteBuf buf) {
        return new SetSafeModeMessage(buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(SetSafeModeMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) {
                return;
            }
            SafeModeData.apply(player, message.explosion, message.impact, message.bullet);
            SafeModeNetwork.sendToPlayer(player, SyncSafeModeMessage.of(player));
        });
        context.setPacketHandled(true);
    }
}
