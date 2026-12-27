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

import cn.blockforge.generated.safeimpactmode.client.ClientVehicleAbilities;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 服务器 → 玩家：同步当前所骑乘载具的主动防御 / 维修工具安装状态与剩余生效/冷却 tick，用于 HUD 显示。
 */
public final class SyncVehicleAbilitiesMessage {

    private final boolean hasActiveDefense;
    private final boolean hasRepairTool;
    private final int activeDefenseCooldownTicks;
    private final int activeDefenseActiveTicks;
    private final int repairCooldownTicks;
    private final int repairActiveTicks;

    public SyncVehicleAbilitiesMessage(boolean hasActiveDefense, boolean hasRepairTool,
                                       int activeDefenseCooldownTicks, int activeDefenseActiveTicks,
                                       int repairCooldownTicks, int repairActiveTicks) {
        this.hasActiveDefense = hasActiveDefense;
        this.hasRepairTool = hasRepairTool;
        this.activeDefenseCooldownTicks = Math.max(0, activeDefenseCooldownTicks);
        this.activeDefenseActiveTicks = Math.max(0, activeDefenseActiveTicks);
        this.repairCooldownTicks = Math.max(0, repairCooldownTicks);
        this.repairActiveTicks = Math.max(0, repairActiveTicks);
    }

    public static void encode(SyncVehicleAbilitiesMessage message, FriendlyByteBuf buf) {
        buf.writeBoolean(message.hasActiveDefense);
        buf.writeBoolean(message.hasRepairTool);
        buf.writeVarInt(message.activeDefenseCooldownTicks);
        buf.writeVarInt(message.activeDefenseActiveTicks);
        buf.writeVarInt(message.repairCooldownTicks);
        buf.writeVarInt(message.repairActiveTicks);
    }

    public static SyncVehicleAbilitiesMessage decode(FriendlyByteBuf buf) {
        return new SyncVehicleAbilitiesMessage(
                buf.readBoolean(), buf.readBoolean(),
                buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(SyncVehicleAbilitiesMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientVehicleAbilities.apply(
                        message.hasActiveDefense, message.hasRepairTool,
                        message.activeDefenseCooldownTicks, message.activeDefenseActiveTicks,
                        message.repairCooldownTicks, message.repairActiveTicks)));
        context.setPacketHandled(true);
    }
}
