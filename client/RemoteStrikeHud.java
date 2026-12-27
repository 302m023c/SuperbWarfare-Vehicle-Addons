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

import cn.blockforge.generated.safeimpactmode.SafeImpactModeMod;
import cn.blockforge.generated.safeimpactmode.strike.MarkedTarget;
import cn.blockforge.generated.safeimpactmode.strike.VehicleRadarMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 屏幕左上角显示已标记目标列表：名称、距离与当前加载状态。
 */
@Mod.EventBusSubscriber(modid = SafeImpactModeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class RemoteStrikeHud {

    private RemoteStrikeHud() {
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("remote_strike_marks", RemoteStrikeHud::render);
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick,
                               int screenWidth, int screenHeight) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null || minecraft.options.hideGui) {
            return;
        }
        List<ClientMarks.ClientMark> marks = ClientMarks.getMarks();
        boolean radarActive = ClientRadar.isActive();
        boolean abilitiesActive = ClientVehicleAbilities.hasAny();
        if (marks.isEmpty() && !radarActive && !abilitiesActive) {
            return;
        }
        Font font = minecraft.font;
        int x = 0;
        int y = 0;
        int lineHeight = 10;
        // 整块信息 HUD（标记信息、雷达、主防/维修冷却）共用客户端配置的位置与字号缩放。
        graphics.pose().pushPose();
        graphics.pose().translate(HudDisplayConfig.x(), HudDisplayConfig.y(), 0.0F);
        float hudScale = (float) HudDisplayConfig.scale();
        graphics.pose().scale(hudScale, hudScale, 1.0F);

        if (!marks.isEmpty()) {
            MutableComponent title = Component.translatable(
                    "remote_strike.hud.title", marks.size(),
                    ClientMarks.getMaxLoadDistance(), ClientMarks.getMaxVisibleDistance(),
                    ClientMarks.getHighlightDistance());
            int maxWidth = font.width(title);
            List<Component> lines = new ArrayList<>(marks.size());
            List<Integer> colors = new ArrayList<>(marks.size());
            ResourceLocation currentDimension = minecraft.level.dimension().location();
            for (ClientMarks.ClientMark mark : marks) {
                String distanceText;
                if (mark.dimensionId.equals(currentDimension)) {
                    double distance = Math.sqrt(minecraft.player.distanceToSqr(mark.x, mark.y, mark.z));
                    distanceText = Math.round(distance) + " 格";
                } else {
                    distanceText = "?";
                }
                Component status = Component.translatable(MarkedTarget.statusTranslationKey(mark.status));
                MutableComponent line = Component.translatable("remote_strike.hud.entry", mark.name, distanceText, status);
                lines.add(line);
                colors.add(statusColor(mark.status));
                maxWidth = Math.max(maxWidth, font.width(line));
            }

            int height = (lines.size() + 1) * lineHeight;
            graphics.fill(x - 3, y - 3, x + maxWidth + 4, y + height + 2, 0x90000000);
            graphics.drawString(font, title, x, y, 0xFF9FE6FF);
            int lineY = y + lineHeight;
            for (int i = 0; i < lines.size(); i++) {
                graphics.drawString(font, lines.get(i), x, lineY, colors.get(i));
                lineY += lineHeight;
            }
            y += height + 4;
        }

        if (radarActive) {
            Component radarLine = radarStatusLine();
            if (radarLine != null) {
                int width = font.width(radarLine);
                graphics.fill(x - 3, y - 3, x + width + 4, y + lineHeight + 2, 0x90000000);
                graphics.drawString(font, radarLine, x, y, 0xFFC7A6FF);
                y += lineHeight + 4;
            }
        }

        if (abilitiesActive) {
            List<Component> abilityLines = new ArrayList<>(2);
            if (ClientVehicleAbilities.hasActiveDefense()) {
                abilityLines.add(activeDefenseStatusLine());
            }
            if (ClientVehicleAbilities.hasRepairTool()) {
                abilityLines.add(repairStatusLine());
            }
            for (Component line : abilityLines) {
                int width = font.width(line);
                graphics.fill(x - 3, y - 3, x + width + 4, y + lineHeight + 2, 0x90000000);
                graphics.drawString(font, line, x, y, 0xFFFFD27F);
                y += lineHeight + 4;
            }
        }
        graphics.pose().popPose();
    }

    private static Component activeDefenseStatusLine() {
        int activeTicks = ClientVehicleAbilities.getActiveDefenseActiveTicks();
        int cooldownTicks = ClientVehicleAbilities.getActiveDefenseCooldownTicks();
        if (activeTicks > 0) {
            return Component.translatable("vehicle_abilities.hud.active_defense.active",
                    formatTicks(activeTicks), formatTicks(cooldownTicks));
        }
        if (cooldownTicks > 0) {
            return Component.translatable("vehicle_abilities.hud.active_defense.cooldown",
                    formatTicks(cooldownTicks));
        }
        return Component.translatable("vehicle_abilities.hud.active_defense.ready");
    }

    private static Component repairStatusLine() {
        int activeTicks = ClientVehicleAbilities.getRepairActiveTicks();
        int cooldownTicks = ClientVehicleAbilities.getRepairCooldownTicks();
        if (activeTicks > 0) {
            return Component.translatable("vehicle_abilities.hud.repair.active",
                    formatTicks(activeTicks), formatTicks(cooldownTicks));
        }
        if (cooldownTicks > 0) {
            return Component.translatable("vehicle_abilities.hud.repair.cooldown",
                    formatTicks(cooldownTicks));
        }
        return Component.translatable("vehicle_abilities.hud.repair.ready");
    }

    private static String formatTicks(int ticks) {
        return String.format(Locale.ROOT, "%.1f", Math.max(0, ticks) / 20.0D);
    }

    private static Component radarStatusLine() {
        VehicleRadarMode mode = ClientRadar.getMode();
        int contacts = ClientRadar.getContactCount();
        if (mode == VehicleRadarMode.PASSIVE) {
            String seconds = String.format(Locale.ROOT, "%.1f",
                    Math.max(0, ClientRadar.getNextPassiveTicks()) / 20.0D);
            return Component.translatable("remote_strike.radar.hud.passive", seconds, contacts);
        }
        if (mode == VehicleRadarMode.ACTIVE) {
            if (ClientRadar.getCooldownTicks() > 0) {
                String seconds = String.format(Locale.ROOT, "%.1f", ClientRadar.getCooldownTicks() / 20.0D);
                return Component.translatable("remote_strike.radar.hud.active_cooldown", seconds, contacts);
            }
            return Component.translatable("remote_strike.radar.hud.active_ready", contacts);
        }
        return null;
    }

    private static int statusColor(byte status) {
        return switch (status) {
            case MarkedTarget.STATUS_LOADED -> 0xFF8CFF8C;
            case MarkedTarget.STATUS_LOADING -> 0xFFFFE08A;
            case MarkedTarget.STATUS_MISSING -> 0xFFFFB347;
            default -> 0xFFFF7A7A;
        };
    }
}
