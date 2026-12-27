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
import cn.blockforge.generated.safeimpactmode.client.ClientSafeMode;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 服务器 → 客户端：同步玩家的三项安全模式开关。
 */
public final class SyncSafeModeMessage {

    private final boolean explosion;
    private final boolean impact;
    private final boolean bullet;

    public SyncSafeModeMessage(boolean explosion, boolean impact, boolean bullet) {
        this.explosion = explosion;
        this.impact = impact;
        this.bullet = bullet;
    }

    public static SyncSafeModeMessage of(Player player) {
        return new SyncSafeModeMessage(
                SafeModeData.isExplosionSafe(player),
                SafeModeData.isImpactSafe(player),
                SafeModeData.isBulletSafe(player)
        );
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

    public static void encode(SyncSafeModeMessage message, FriendlyByteBuf buf) {
        buf.writeBoolean(message.explosion);
        buf.writeBoolean(message.impact);
        buf.writeBoolean(message.bullet);
    }

    public static SyncSafeModeMessage decode(FriendlyByteBuf buf) {
        return new SyncSafeModeMessage(buf.readBoolean(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(SyncSafeModeMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientSafeMode.set(message.explosion, message.impact, message.bullet)));
        context.setPacketHandled(true);
    }
}
