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
package cn.blockforge.generated.safeimpactmode.command;

import cn.blockforge.generated.safeimpactmode.SafeImpactModeMod;
import cn.blockforge.generated.safeimpactmode.SafeModeData;
import cn.blockforge.generated.safeimpactmode.SafeModeType;
import cn.blockforge.generated.safeimpactmode.network.SafeModeNetwork;
import cn.blockforge.generated.safeimpactmode.network.SyncSafeModeMessage;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * {@code /safemode} 命令：
 * <ul>
 *     <li>{@code /safemode} —— 查看三项安全模式状态；</li>
 *     <li>{@code /safemode <explosion|impact|bullet> [on|off|toggle]} —— 修改某一项；</li>
 *     <li>{@code /safemode all [on|off|toggle]} —— 一次修改三项。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID)
public final class SafeModeCommand {

    private SafeModeCommand() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("safemode")
                .executes(context -> showStatus(context.getSource()));

        for (SafeModeType type : SafeModeType.values()) {
            root.then(Commands.literal(type.getId())
                    .executes(context -> applyType(context.getSource(), type, null))
                    .then(Commands.literal("on").executes(context -> applyType(context.getSource(), type, true)))
                    .then(Commands.literal("off").executes(context -> applyType(context.getSource(), type, false)))
                    .then(Commands.literal("toggle").executes(context -> applyType(context.getSource(), type, null))));
        }

        root.then(Commands.literal("all")
                .then(Commands.literal("on").executes(context -> applyAll(context.getSource(), true)))
                .then(Commands.literal("off").executes(context -> applyAll(context.getSource(), false)))
                .then(Commands.literal("toggle").executes(context -> applyAll(context.getSource(), null))));

        event.getDispatcher().register(root);
    }

    private static int showStatus(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        MutableComponent message = Component.translatable("command.safe_impact_mode.header");
        for (SafeModeType type : SafeModeType.values()) {
            message.append(Component.literal("\n"))
                    .append(Component.translatable("command.safe_impact_mode.line",
                            type.getDisplayName(), stateText(SafeModeData.isSafe(player, type))));
        }
        source.sendSuccess(() -> message, false);
        return 1;
    }

    private static int applyType(CommandSourceStack source, SafeModeType type, Boolean value) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean result = value != null ? value : !SafeModeData.isSafe(player, type);
        SafeModeData.set(player, type, result);
        SafeModeNetwork.sendToPlayer(player, SyncSafeModeMessage.of(player));
        source.sendSuccess(() -> Component.translatable("command.safe_impact_mode.set",
                type.getDisplayName(), stateText(result)), true);
        return 1;
    }

    private static int applyAll(CommandSourceStack source, Boolean value) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        boolean allOn = SafeModeData.isExplosionSafe(player)
                && SafeModeData.isImpactSafe(player)
                && SafeModeData.isBulletSafe(player);
        boolean result = value != null ? value : !allOn;
        SafeModeData.apply(player, result, result, result);
        SafeModeNetwork.sendToPlayer(player, SyncSafeModeMessage.of(player));
        source.sendSuccess(() -> Component.translatable("command.safe_impact_mode.set_all", stateText(result)), true);
        return 1;
    }

    private static Component stateText(boolean on) {
        return Component.translatable(on ? "safe_impact_mode.state.on" : "safe_impact_mode.state.off");
    }
}
