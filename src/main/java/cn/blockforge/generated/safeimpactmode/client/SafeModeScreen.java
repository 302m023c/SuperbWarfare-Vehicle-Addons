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

import cn.blockforge.generated.safeimpactmode.SafeModeType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

/**
 * 安全模式设置界面：三个独立开关 + 全部开启 / 全部关闭 + 完成。
 */
public class SafeModeScreen extends Screen {

    private static final int COLOR_TITLE = 0xFFFFFF;
    private static final int COLOR_HINT = 0xA0A0A0;

    private final Button[] typeButtons = new Button[SafeModeType.values().length];

    public SafeModeScreen() {
        super(Component.translatable("gui.safe_impact_mode.title"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 70;
        int buttonWidth = 220;
        int buttonHeight = 20;
        int gap = 25;

        SafeModeType[] types = SafeModeType.values();
        for (int i = 0; i < types.length; i++) {
            SafeModeType type = types[i];
            Button button = Button.builder(labelFor(type), pressed -> {
                        ClientSafeMode.toggle(type);
                        this.refreshLabels();
                    })
                    .bounds(centerX - buttonWidth / 2, top + i * gap, buttonWidth, buttonHeight)
                    .build();
            this.typeButtons[i] = button;
            this.addRenderableWidget(button);
        }

        int allY = top + types.length * gap + 10;
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.safe_impact_mode.all_on"),
                        pressed -> {
                            ClientSafeMode.setAll(true);
                            this.refreshLabels();
                        })
                .bounds(centerX - 110, allY, 108, buttonHeight)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.safe_impact_mode.all_off"),
                        pressed -> {
                            ClientSafeMode.setAll(false);
                            this.refreshLabels();
                        })
                .bounds(centerX + 2, allY, 108, buttonHeight)
                .build());

        int doneY = allY + gap + 8;
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.safe_impact_mode.done"),
                        pressed -> this.onClose())
                .bounds(centerX - 50, doneY, 100, buttonHeight)
                .build());

        ClientSafeMode.requestSync();
    }

    private Component labelFor(SafeModeType type) {
        boolean on = ClientSafeMode.get(type);
        return Component.translatable("gui.safe_impact_mode.toggle",
                type.getDisplayName(),
                Component.translatable(on ? "safe_impact_mode.state.on" : "safe_impact_mode.state.off"));
    }

    private void refreshLabels() {
        SafeModeType[] types = SafeModeType.values();
        for (int i = 0; i < types.length; i++) {
            if (this.typeButtons[i] != null) {
                this.typeButtons[i].setMessage(labelFor(types[i]));
            }
        }
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 100, COLOR_TITLE);
        guiGraphics.drawCenteredString(this.font,
                Component.translatable("gui.safe_impact_mode.hint1"),
                this.width / 2, this.height / 2 + 78, COLOR_HINT);
        guiGraphics.drawCenteredString(this.font,
                Component.translatable("gui.safe_impact_mode.hint2"),
                this.width / 2, this.height / 2 + 90, COLOR_HINT);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
