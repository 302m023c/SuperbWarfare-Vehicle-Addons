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

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

/**
 * 游戏内 HUD 显示设置：调整整块信息 HUD（标记信息、雷达、主防/维修冷却）的 X/Y 位置与字号缩放。
 * 由默认 Page Up 键打开；修改会写入客户端配置 superbwarfare_vehicle_addons-client.toml。
 */
public final class HudSettingsScreen extends Screen {

    private EditBox xBox;
    private EditBox yBox;
    private EditBox scaleBox;
    private String statusKey = "";
    private boolean statusError;

    public HudSettingsScreen() {
        super(Component.translatable("gui.superbwarfare_vehicle_addons.hud_settings.title"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 90;
        this.xBox = new EditBox(this.font, centerX - 90, top + 18, 100, 20,
                Component.translatable("gui.superbwarfare_vehicle_addons.hud_settings.x"));
        this.xBox.setMaxLength(8);
        this.xBox.setValue(String.valueOf(HudDisplayConfig.x()));
        this.addRenderableWidget(this.xBox);
        this.yBox = new EditBox(this.font, centerX - 90, top + 48, 100, 20,
                Component.translatable("gui.superbwarfare_vehicle_addons.hud_settings.y"));
        this.yBox.setMaxLength(8);
        this.yBox.setValue(String.valueOf(HudDisplayConfig.y()));
        this.addRenderableWidget(this.yBox);
        this.scaleBox = new EditBox(this.font, centerX - 90, top + 78, 100, 20,
                Component.translatable("gui.superbwarfare_vehicle_addons.hud_settings.scale"));
        this.scaleBox.setMaxLength(8);
        this.scaleBox.setValue(String.valueOf(HudDisplayConfig.scale()));
        this.addRenderableWidget(this.scaleBox);

        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.superbwarfare_vehicle_addons.hud_settings.apply"),
                        pressed -> this.applyValues())
                .bounds(centerX - 100, top + 110, 95, 20).build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.superbwarfare_vehicle_addons.hud_settings.reset"),
                        pressed -> {
                            HudDisplayConfig.resetDefaults();
                            this.xBox.setValue(String.valueOf(HudDisplayConfig.x()));
                            this.yBox.setValue(String.valueOf(HudDisplayConfig.y()));
                            this.scaleBox.setValue(String.valueOf(HudDisplayConfig.scale()));
                            this.statusKey = "gui.superbwarfare_vehicle_addons.hud_settings.applied";
                            this.statusError = false;
                        })
                .bounds(centerX + 5, top + 110, 95, 20).build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.remote_strike.share.back"),
                        pressed -> this.onClose())
                .bounds(centerX - 100, top + 138, 200, 20).build());
    }

    private void applyValues() {
        try {
            int x = Integer.parseInt(this.xBox.getValue().trim());
            int y = Integer.parseInt(this.yBox.getValue().trim());
            double scale = Double.parseDouble(this.scaleBox.getValue().trim());
            if (x < HudDisplayConfig.MIN_POSITION || x > HudDisplayConfig.MAX_POSITION
                    || y < HudDisplayConfig.MIN_POSITION || y > HudDisplayConfig.MAX_POSITION
                    || !(scale >= HudDisplayConfig.MIN_SCALE && scale <= HudDisplayConfig.MAX_SCALE)) {
                throw new NumberFormatException("out of range");
            }
            HudDisplayConfig.apply(x, y, scale);
            this.xBox.setValue(Integer.toString(x));
            this.yBox.setValue(Integer.toString(y));
            this.scaleBox.setValue(Double.toString(scale));
            this.statusKey = "gui.superbwarfare_vehicle_addons.hud_settings.applied";
            this.statusError = false;
        } catch (NumberFormatException exception) {
            this.statusKey = "gui.superbwarfare_vehicle_addons.hud_settings.invalid";
            this.statusError = true;
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        int centerX = this.width / 2;
        int top = this.height / 2 - 90;
        graphics.drawCenteredString(this.font, this.title, centerX, top, 0xFFFFFFFF);
        graphics.drawString(this.font,
                Component.translatable("gui.superbwarfare_vehicle_addons.hud_settings.x"),
                centerX - 90, top + 7, 0xFFC0C0C0);
        graphics.drawString(this.font,
                Component.translatable("gui.superbwarfare_vehicle_addons.hud_settings.y"),
                centerX - 90, top + 37, 0xFFC0C0C0);
        graphics.drawString(this.font,
                Component.translatable("gui.superbwarfare_vehicle_addons.hud_settings.scale"),
                centerX - 90, top + 67, 0xFFC0C0C0);
        graphics.drawString(this.font, "0 - 2000", centerX + 20, top + 24, 0xFFA0A0A0);
        graphics.drawString(this.font, "0 - 2000", centerX + 20, top + 54, 0xFFA0A0A0);
        graphics.drawString(this.font,
                String.format(java.util.Locale.ROOT, "%.1f - %.1f",
                        HudDisplayConfig.MIN_SCALE, HudDisplayConfig.MAX_SCALE),
                centerX + 20, top + 84, 0xFFA0A0A0);
        if (!this.statusKey.isEmpty()) {
            graphics.drawCenteredString(this.font, Component.translatable(this.statusKey),
                    centerX, top + 166, this.statusError ? 0xFFFF7070 : 0xFF8CFF8C);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
