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
package cn.blockforge.generated.safeimpactmode.addon;

import cn.blockforge.generated.safeimpactmode.SafeImpactModeMod;
import cn.blockforge.generated.safeimpactmode.client.VehicleAddonKeybinds;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/**
 * 8 格载具组件界面。按打开组件界面的键位（默认 ]）或 ESC 关闭。
 */
public final class VehicleAddonScreen extends AbstractContainerScreen<VehicleAddonMenu> {

    private static final ResourceLocation TEXTURE =
            new ResourceLocation(SafeImpactModeMod.MOD_ID, "textures/gui/vehicle_addons.png");

    public VehicleAddonScreen(VehicleAddonMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFE6F2FF);
        // 三种组件现在各有独立黑名单，不能再只按雷达资格显示统一的“可/不可安装”提示。
        Component hint = Component.translatable("gui.safe_impact_mode.vehicle_addons.eligibility_hint");
        graphics.drawString(this.font, hint, 8, 56, 0xFFC0C0C0);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX,
                this.inventoryLabelY, 0xFFD0D0D0);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (VehicleAddonKeybinds.OPEN_VEHICLE_ADDONS.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
