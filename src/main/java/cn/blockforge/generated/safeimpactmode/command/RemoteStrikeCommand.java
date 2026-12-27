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
import cn.blockforge.generated.safeimpactmode.strike.MarkedTarget;
import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeConfig;
import cn.blockforge.generated.safeimpactmode.strike.RemoteStrikeManager;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/**
 * {@code /remotestrike} 命令：
 * <ul>
 *     <li>{@code /remotestrike list} —— 查看自己的标记目标；</li>
 *     <li>{@code /remotestrike clear} —— 清除自己的全部标记；</li>
 *     <li>{@code /remotestrike maxdistance [reset|<值>]} —— 查看 / 修改最大加载距离（默认 1024 格）。</li>
 *     <li>{@code /remotestrike maxvisibledistance [reset|<值>]} —— 查看 / 修改最大可见距离（默认 512 格）。</li>
 *     <li>{@code /remotestrike highlightdistance [reset|<值>]} —— 查看 / 修改高亮距离（默认 512 格，0 为关闭）。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID)
public final class RemoteStrikeCommand {

    private RemoteStrikeCommand() {
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("remotestrike")
                .then(Commands.literal("list").executes(context -> list(context.getSource())))
                .then(Commands.literal("clear").executes(context -> clear(context.getSource())))
                .then(Commands.literal("maxdistance")
                        .executes(context -> showMaxDistance(context.getSource()))
                        .then(Commands.literal("reset")
                                .executes(context -> setMaxDistance(context.getSource(),
                                        RemoteStrikeConfig.DEFAULT_MAX_LOAD_DISTANCE, false)))
                        .then(Commands.argument("value", IntegerArgumentType.integer(
                                        RemoteStrikeConfig.MIN_MAX_LOAD_DISTANCE,
                                        RemoteStrikeConfig.MAX_MAX_LOAD_DISTANCE))
                                .executes(context -> setMaxDistance(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "value"), true))))
                .then(Commands.literal("maxvisibledistance")
                        .executes(context -> showMaxVisibleDistance(context.getSource()))
                        .then(Commands.literal("reset")
                                .executes(context -> setMaxVisibleDistance(context.getSource(),
                                        RemoteStrikeConfig.DEFAULT_MAX_VISIBLE_DISTANCE, false)))
                        .then(Commands.argument("value", IntegerArgumentType.integer(
                                        RemoteStrikeConfig.MIN_MAX_VISIBLE_DISTANCE,
                                        RemoteStrikeConfig.MAX_MAX_VISIBLE_DISTANCE))
                                .executes(context -> setMaxVisibleDistance(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "value"), true))))
                .then(Commands.literal("highlightdistance")
                        .executes(context -> showHighlightDistance(context.getSource()))
                        .then(Commands.literal("reset")
                                .executes(context -> setHighlightDistance(context.getSource(),
                                        RemoteStrikeConfig.DEFAULT_HIGHLIGHT_DISTANCE, false)))
                        .then(Commands.argument("value", IntegerArgumentType.integer(
                                        RemoteStrikeConfig.MIN_HIGHLIGHT_DISTANCE,
                                        RemoteStrikeConfig.MAX_HIGHLIGHT_DISTANCE))
                                .executes(context -> setHighlightDistance(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "value"), true)))));
    }

    private static int list(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        List<MarkedTarget> marks = RemoteStrikeManager.getMarks(player);
        if (marks.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("remote_strike.command.list_empty"), false);
            return 0;
        }
        MutableComponent message = Component.translatable("remote_strike.command.list_header", marks.size());
        int index = 1;
        for (MarkedTarget mark : marks) {
            Component distanceText;
            if (mark.dimensionId.equals(player.level().dimension().location())) {
                double distance = Math.sqrt(player.distanceToSqr(mark.x, mark.y, mark.z));
                distanceText = Component.literal(Math.round(distance) + " 格");
            } else {
                distanceText = Component.literal("?");
            }
            message.append(Component.literal("\n")).append(Component.translatable(
                    "remote_strike.command.list_line",
                    index++,
                    mark.displayName(),
                    distanceText,
                    Component.translatable(MarkedTarget.statusTranslationKey(mark.status))
            ));
        }
        final MutableComponent result = message;
        source.sendSuccess(() -> result, false);
        return marks.size();
    }

    private static int clear(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        int removed = RemoteStrikeManager.clearMarks(player);
        source.sendSuccess(() -> Component.translatable("remote_strike.command.cleared", removed), true);
        return removed;
    }

    private static int showMaxDistance(CommandSourceStack source) {
        int current = RemoteStrikeConfig.maxLoadDistance();
        source.sendSuccess(() -> Component.translatable(
                "remote_strike.command.maxdistance.current", current), false);
        return current;
    }

    private static int setMaxDistance(CommandSourceStack source, int value, boolean explicit) {
        // 单人存档里房主默认没有 OP 权限，也允许直接改；多人服务器需要管理员权限
        if (!source.hasPermission(2) && !source.getServer().isSingleplayer()) {
            source.sendFailure(Component.translatable("remote_strike.command.no_permission"));
            return 0;
        }
        RemoteStrikeConfig.setMaxLoadDistance(value);
        RemoteStrikeManager.refreshAllTracking(source.getServer());
        RemoteStrikeManager.syncAll(source.getServer());
        source.sendSuccess(() -> Component.translatable(
                explicit ? "remote_strike.command.maxdistance.set" : "remote_strike.command.maxdistance.reset",
                value), true);
        return value;
    }

    private static int showMaxVisibleDistance(CommandSourceStack source) {
        int current = RemoteStrikeConfig.maxVisibleDistance();
        int effective = RemoteStrikeConfig.effectiveMaxVisibleDistance();
        if (effective < current) {
            source.sendSuccess(() -> Component.translatable(
                    "remote_strike.command.maxvisibledistance.current_limited", current, effective), false);
        } else {
            source.sendSuccess(() -> Component.translatable(
                    "remote_strike.command.maxvisibledistance.current", current), false);
        }
        return current;
    }

    private static int setMaxVisibleDistance(CommandSourceStack source, int value, boolean explicit) {
        if (!source.hasPermission(2) && !source.getServer().isSingleplayer()) {
            source.sendFailure(Component.translatable("remote_strike.command.no_permission"));
            return 0;
        }
        RemoteStrikeConfig.setMaxVisibleDistance(value);
        RemoteStrikeManager.refreshAllTracking(source.getServer());
        RemoteStrikeManager.syncAll(source.getServer());
        source.sendSuccess(() -> Component.translatable(
                explicit ? "remote_strike.command.maxvisibledistance.set" : "remote_strike.command.maxvisibledistance.reset",
                value), true);
        int effective = RemoteStrikeConfig.effectiveMaxVisibleDistance();
        if (effective < value) {
            source.sendSuccess(() -> Component.translatable(
                    "remote_strike.command.maxvisibledistance.limited", effective), false);
        }
        return value;
    }

    private static int showHighlightDistance(CommandSourceStack source) {
        int current = RemoteStrikeConfig.highlightDistance();
        int effective = RemoteStrikeConfig.effectiveHighlightDistance();
        if (effective < current) {
            source.sendSuccess(() -> Component.translatable(
                    "remote_strike.command.highlightdistance.current_limited", current, effective), false);
        } else {
            source.sendSuccess(() -> Component.translatable(
                    "remote_strike.command.highlightdistance.current", current), false);
        }
        return current;
    }

    private static int setHighlightDistance(CommandSourceStack source, int value, boolean explicit) {
        if (!source.hasPermission(2) && !source.getServer().isSingleplayer()) {
            source.sendFailure(Component.translatable("remote_strike.command.no_permission"));
            return 0;
        }
        RemoteStrikeConfig.setHighlightDistance(value);
        // 高亮是客户端效果，只需把新的生效距离同步给有标记的玩家。
        RemoteStrikeManager.syncAll(source.getServer());
        source.sendSuccess(() -> Component.translatable(
                explicit ? "remote_strike.command.highlightdistance.set" : "remote_strike.command.highlightdistance.reset",
                value), true);
        int effective = RemoteStrikeConfig.effectiveHighlightDistance();
        if (effective < value) {
            source.sendSuccess(() -> Component.translatable(
                    "remote_strike.command.highlightdistance.limited", effective), false);
        }
        return value;
    }
}
