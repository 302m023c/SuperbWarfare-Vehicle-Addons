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

import cn.blockforge.generated.safeimpactmode.network.SafeModeNetwork;
import cn.blockforge.generated.safeimpactmode.network.UnmarkTargetMessage;
import cn.blockforge.generated.safeimpactmode.strike.MarkedTarget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * “已标记目标”界面：浏览自己的全部标记（名称、距离、状态），并可逐条删除。
 *
 * <p>数据来自服务端同步的 {@link ClientMarks} 快照（包含所有维度和距离的标记），
 * 所以即使目标已经超出渲染距离、当前维度不同或客户端没有对应实体，也仍然会出现在列表里。
 * 删除操作按标记记录中的实体 UUID 发送给服务端；服务端删除成功后会立刻回传新的标记列表，
 * 界面在下一次 tick 自动重建以反映最新内容。</p>
 */
public class MarkedTargetsScreen extends Screen {

    private static final int COLOR_TITLE = 0xFFFFFF;
    private static final int COLOR_SUBTITLE = 0xA0D8F0;
    private static final int COLOR_TEXT = 0xE8E8E8;
    private static final int COLOR_HINT = 0xA0A0A0;
    private static final int COLOR_ROW_BG = 0x90101018;

    private static final int LIST_TOP = 44;
    private static final int ROW_HEIGHT = 24;
    private static final int ROW_STRIDE = 28;
    private static final int MAX_ROWS_PER_PAGE = 8;
    private static final int DELETE_BUTTON_WIDTH = 56;
    private static final int SHARE_BUTTON_WIDTH = 56;
    private static final int BUTTON_GAP = 4;
    private static final int MIN_ROW_WIDTH = 300;
    private static final int MAX_ROW_WIDTH = 460;
    private static final int FOOTER_SPACE = 76;

    private List<ClientMarks.ClientMark> lastMarks = Collections.emptyList();
    private int page;
    private int pageSize = 4;
    private int pageCount = 1;
    private int rowWidth = MIN_ROW_WIDTH;

    public MarkedTargetsScreen() {
        super(Component.translatable("gui.remote_strike.browser.title"));
    }

    @Override
    protected void init() {
        this.lastMarks = ClientMarks.getMarks();
        this.rowWidth = Math.min(MAX_ROW_WIDTH, Math.max(MIN_ROW_WIDTH, this.width - 32));
        int available = this.height - LIST_TOP - FOOTER_SPACE;
        this.pageSize = Math.max(1, Math.min(MAX_ROWS_PER_PAGE, available / ROW_STRIDE));
        this.pageCount = Math.max(1, (this.lastMarks.size() + this.pageSize - 1) / this.pageSize);
        if (this.page >= this.pageCount) {
            this.page = this.pageCount - 1;
        }
        if (this.page < 0) {
            this.page = 0;
        }

        int centerX = this.width / 2;
        int rowX = centerX - this.rowWidth / 2;
        int firstIndex = this.page * this.pageSize;
        int lastIndex = Math.min(this.lastMarks.size(), firstIndex + this.pageSize);
        for (int i = firstIndex; i < lastIndex; i++) {
            final ClientMarks.ClientMark mark = this.lastMarks.get(i);
            UUID targetId = mark.entityId;
            int rowY = LIST_TOP + (i - firstIndex) * ROW_STRIDE;
            int deleteX = rowX + this.rowWidth - DELETE_BUTTON_WIDTH - 4;
            Button share = Button.builder(
                            Component.translatable("gui.remote_strike.browser.share"),
                            pressed -> {
                                if (this.minecraft != null) {
                                    this.minecraft.setScreen(new ShareMarkedTargetScreen(mark));
                                }
                            })
                    .bounds(deleteX - SHARE_BUTTON_WIDTH - BUTTON_GAP, rowY + 2,
                            SHARE_BUTTON_WIDTH, 20)
                    .build();
            this.addRenderableWidget(share);
            Button delete = Button.builder(
                            Component.translatable("gui.remote_strike.browser.delete"),
                            pressed -> SafeModeNetwork.sendToServer(new UnmarkTargetMessage(targetId)))
                    .bounds(deleteX, rowY + 2, DELETE_BUTTON_WIDTH, 20)
                    .build();
            this.addRenderableWidget(delete);
        }

        int footerY = LIST_TOP + this.pageSize * ROW_STRIDE + 2;
        if (this.pageCount > 1) {
            this.addRenderableWidget(Button.builder(
                            Component.translatable("gui.remote_strike.browser.prev"),
                            pressed -> {
                                if (this.page > 0) {
                                    this.page--;
                                    this.rebuildWidgets();
                                }
                            })
                    .bounds(centerX - 130, footerY, 70, 20)
                    .build());
            this.addRenderableWidget(Button.builder(
                            Component.translatable("gui.remote_strike.browser.next"),
                            pressed -> {
                                if (this.page < this.pageCount - 1) {
                                    this.page++;
                                    this.rebuildWidgets();
                                }
                            })
                    .bounds(centerX + 60, footerY, 70, 20)
                    .build());
            footerY += 26;
        }
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.remote_strike.browser.close"),
                        pressed -> this.onClose())
                .bounds(centerX - 50, footerY, 100, 20)
                .build());
    }

    @Override
    public void tick() {
        super.tick();
        // 服务端每秒及标记变化时都会同步一个新的不可变列表；列表变了就重建控件。
        if (ClientMarks.getMarks() != this.lastMarks) {
            this.rebuildWidgets();
        }
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        guiGraphics.drawCenteredString(this.font, this.title, centerX, 8, COLOR_TITLE);
        List<ClientMarks.ClientMark> marks = this.lastMarks;
        guiGraphics.drawCenteredString(this.font,
                Component.translatable("gui.remote_strike.browser.subtitle", marks.size(),
                        ClientMarks.getMaxVisibleDistance(), ClientMarks.getHighlightDistance()),
                centerX, 22, COLOR_SUBTITLE);

        if (marks.isEmpty()) {
            guiGraphics.drawCenteredString(this.font,
                    Component.translatable("gui.remote_strike.browser.empty"),
                    centerX, this.height / 2 - 16, COLOR_HINT);
            return;
        }

        int rowX = centerX - this.rowWidth / 2;
        int firstIndex = this.page * this.pageSize;
        int lastIndex = Math.min(marks.size(), firstIndex + this.pageSize);
        ResourceLocation currentDimension = this.minecraft != null && this.minecraft.level != null
                ? this.minecraft.level.dimension().location() : null;
        int textLeft = rowX + 8;
        int maxTextWidth = Math.max(40,
                this.rowWidth - DELETE_BUTTON_WIDTH - SHARE_BUTTON_WIDTH - 20);
        for (int i = firstIndex; i < lastIndex; i++) {
            ClientMarks.ClientMark mark = marks.get(i);
            int rowY = LIST_TOP + (i - firstIndex) * ROW_STRIDE;
            guiGraphics.fill(rowX, rowY, rowX + this.rowWidth, rowY + ROW_HEIGHT, COLOR_ROW_BG);
            guiGraphics.fill(rowX, rowY, rowX + 2, rowY + ROW_HEIGHT, statusColor(mark.status));

            Component entry = Component.translatable("gui.remote_strike.browser.entry", i + 1, mark.name);
            guiGraphics.drawString(this.font, trim(entry, maxTextWidth), textLeft, rowY + 2, COLOR_TEXT);

            Component distanceText;
            if (currentDimension != null && mark.dimensionId.equals(currentDimension)
                    && this.minecraft != null && this.minecraft.player != null) {
                double distance = Math.sqrt(this.minecraft.player.distanceToSqr(mark.x, mark.y, mark.z));
                distanceText = Component.translatable("remote_strike.distance.blocks", Math.round(distance));
            } else {
                distanceText = Component.translatable("gui.remote_strike.browser.other_dimension");
            }
            Component info = Component.translatable("gui.remote_strike.browser.info", distanceText,
                    Component.translatable(MarkedTarget.statusTranslationKey(mark.status)));
            guiGraphics.drawString(this.font, trim(info, maxTextWidth), textLeft, rowY + 13, COLOR_HINT);
        }

        if (this.pageCount > 1) {
            guiGraphics.drawCenteredString(this.font,
                    Component.translatable("gui.remote_strike.browser.page", this.page + 1, this.pageCount),
                    centerX, LIST_TOP + this.pageSize * ROW_STRIDE + 8, COLOR_SUBTITLE);
        }
    }

    private Component trim(Component text, int maxWidth) {
        if (this.font.width(text) <= maxWidth) {
            return text;
        }
        String clipped = this.font.plainSubstrByWidth(text.getString(), Math.max(0, maxWidth - 6));
        return Component.literal(clipped + "…");
    }

    private static int statusColor(byte status) {
        return switch (status) {
            case MarkedTarget.STATUS_LOADED -> 0xFF8CFF8C;
            case MarkedTarget.STATUS_LOADING -> 0xFFFFE08A;
            case MarkedTarget.STATUS_MISSING -> 0xFFFFB347;
            default -> 0xFFFF7A7A;
        };
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
