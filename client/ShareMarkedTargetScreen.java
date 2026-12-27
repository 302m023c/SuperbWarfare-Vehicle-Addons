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
import cn.blockforge.generated.safeimpactmode.network.ShareMarkMessage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * 分享单条标记的界面：可分享给同一计分板队伍的在线玩家、所有在线玩家，
 * 或按在线玩家名称 / UUID 分享给一名指定玩家。
 *
 * <p>指定玩家输入框右侧的 ▼ 小按钮可展开在线玩家列表直接点选；
 * 输入框还支持类似命令补全的 Tab 自动补全（在线玩家名称或 UUID，随输入内容过滤）。</p>
 */
public final class ShareMarkedTargetScreen extends Screen {

    private static final int COLOR_TITLE = 0xFFFFFF;
    private static final int COLOR_SUBTITLE = 0xA0D8F0;
    private static final int COLOR_HINT = 0xC0C0C0;
    private static final int BUTTON_WIDTH = 220;
    private static final int PICKER_BUTTON_WIDTH = 25;
    private static final int SELECTOR_ROW_HEIGHT = 12;
    private static final int SELECTOR_MAX_ROWS = 8;

    private final ClientMarks.ClientMark target;
    private EditBox playerIdBox;
    private boolean selectorOpen;
    private int selectorScroll;

    public ShareMarkedTargetScreen(ClientMarks.ClientMark target) {
        super(Component.translatable("gui.remote_strike.share.title"));
        this.target = target;
    }

    private int contentLeft() {
        return this.width / 2 - BUTTON_WIDTH / 2;
    }

    private int contentTop() {
        return this.height / 2 - 85;
    }

    private int selectorPanelTop() {
        return contentTop() + 118;
    }

    private int selectorMaxRows() {
        int available = this.height - selectorPanelTop() - 4;
        return Math.max(1, Math.min(SELECTOR_MAX_ROWS, available / SELECTOR_ROW_HEIGHT));
    }

    @Override
    protected void init() {
        int buttonX = contentLeft();
        int top = contentTop();
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.remote_strike.share.team"),
                        pressed -> this.send(ShareMarkMessage.MODE_TEAM, ""))
                .bounds(buttonX, top + 34, BUTTON_WIDTH, 20)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.remote_strike.share.all"),
                        pressed -> this.send(ShareMarkMessage.MODE_ALL, ""))
                .bounds(buttonX, top + 58, BUTTON_WIDTH, 20)
                .build());

        int fieldWidth = BUTTON_WIDTH - PICKER_BUTTON_WIDTH - 2;
        this.playerIdBox = new EditBox(this.font, buttonX, top + 96, fieldWidth, 20,
                Component.translatable("gui.remote_strike.share.player_label"));
        this.playerIdBox.setMaxLength(64);
        this.addRenderableWidget(this.playerIdBox);
        // 小按钮：展开/收起在线玩家列表，可直接点选要分享给的那名玩家。
        this.addRenderableWidget(Button.builder(Component.literal("▼"), pressed -> {
                    this.selectorOpen = !this.selectorOpen;
                    this.selectorScroll = 0;
                })
                .bounds(buttonX + fieldWidth + 2, top + 96, PICKER_BUTTON_WIDTH, 20)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.remote_strike.share.player_button"),
                        pressed -> this.send(ShareMarkMessage.MODE_PLAYER, this.playerIdBox.getValue()))
                .bounds(buttonX, top + 132, BUTTON_WIDTH, 20)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.remote_strike.share.back"),
                        pressed -> this.onClose())
                .bounds(buttonX, top + 158, BUTTON_WIDTH, 20)
                .build());
    }

    private void send(int mode, String query) {
        SafeModeNetwork.sendToServer(new ShareMarkMessage(target.entityId, mode, query == null ? "" : query.trim()));
    }

    /** 当前客户端连接中的在线玩家名称，按字母排序。 */
    private List<String> onlineNames() {
        if (this.minecraft == null || this.minecraft.getConnection() == null) {
            return List.of();
        }
        List<String> names = new ArrayList<>();
        for (PlayerInfo info : this.minecraft.getConnection().getOnlinePlayers()) {
            String name = info.getProfile().getName();
            if (name != null && !name.isEmpty()) {
                names.add(name);
            }
        }
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }

    /** 可补全的目标：在线玩家名称与 UUID 字符串。 */
    private List<String> onlineTargets() {
        List<String> targets = new ArrayList<>();
        if (this.minecraft == null || this.minecraft.getConnection() == null) {
            return targets;
        }
        List<PlayerInfo> players = new ArrayList<>(this.minecraft.getConnection().getOnlinePlayers());
        players.sort(Comparator.comparing(info -> info.getProfile().getName(), String.CASE_INSENSITIVE_ORDER));
        for (PlayerInfo info : players) {
            targets.add(info.getProfile().getName());
            targets.add(info.getProfile().getId().toString());
        }
        return targets;
    }

    /** 命令式补全：优先前缀匹配，否则包含匹配；空输入时只列出在线玩家名称。 */
    private List<String> matchingTargets() {
        String query = this.playerIdBox == null ? "" : this.playerIdBox.getValue().trim();
        if (query.isEmpty()) {
            return onlineNames();
        }
        String lower = query.toLowerCase(Locale.ROOT);
        List<String> targets = onlineTargets();
        List<String> prefixMatches = new ArrayList<>();
        List<String> containsMatches = new ArrayList<>();
        for (String target : targets) {
            String targetLower = target.toLowerCase(Locale.ROOT);
            if (targetLower.startsWith(lower)) {
                prefixMatches.add(target);
            } else if (targetLower.contains(lower)) {
                containsMatches.add(target);
            }
        }
        return prefixMatches.isEmpty() ? containsMatches : prefixMatches;
    }

    private void cycleCompletion() {
        List<String> matches = matchingTargets();
        if (matches.isEmpty()) {
            return;
        }
        String current = this.playerIdBox.getValue().trim();
        int currentIndex = -1;
        for (int i = 0; i < matches.size(); i++) {
            if (matches.get(i).equalsIgnoreCase(current)) {
                currentIndex = i;
                break;
            }
        }
        String next = matches.get((currentIndex + 1) % matches.size());
        this.playerIdBox.setValue(next);
        this.playerIdBox.setCursorPosition(next.length());
        this.playerIdBox.setHighlightPos(next.length());
        this.playerIdBox.setFocused(true);
        this.selectorOpen = false;
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        int centerX = this.width / 2;
        int buttonX = contentLeft();
        int top = contentTop();
        graphics.drawCenteredString(this.font, this.title, centerX, top, COLOR_TITLE);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.remote_strike.share.target", target.name),
                centerX, top + 14, COLOR_SUBTITLE);
        graphics.drawCenteredString(this.font,
                Component.translatable("gui.remote_strike.share.player_label"),
                centerX, top + 82, COLOR_HINT);

        if (this.selectorOpen) {
            this.renderOnlinePlayerSelector(graphics, mouseX, mouseY);
        } else if (this.playerIdBox != null
                && (this.playerIdBox.isFocused() || !this.playerIdBox.getValue().trim().isEmpty())) {
            List<String> matches = matchingTargets();
            Component hint;
            int color;
            if (matches.isEmpty()) {
                hint = Component.translatable("gui.remote_strike.share.autocomplete_none");
                color = 0xFFFF9090;
            } else {
                int shown = Math.min(4, matches.size());
                String preview = String.join(", ", matches.subList(0, shown))
                        + (matches.size() > shown ? " …" : "");
                hint = Component.translatable("gui.remote_strike.share.autocomplete_hint", preview);
                color = 0xFFFFE08A;
            }
            graphics.drawString(this.font, hint, buttonX, top + 118, color);
        }
    }

    private void renderOnlinePlayerSelector(GuiGraphics graphics, int mouseX, int mouseY) {
        int left = contentLeft();
        int panelTop = selectorPanelTop();
        List<String> names = onlineNames();
        int maxRows = selectorMaxRows();
        int rows = Math.min(names.size(), maxRows);
        this.selectorScroll = Math.max(0, Math.min(this.selectorScroll, Math.max(0, names.size() - maxRows)));
        int panelHeight = Math.max(1, rows) * SELECTOR_ROW_HEIGHT + 4;
        graphics.fill(left - 2, panelTop - 2, left + BUTTON_WIDTH + 2, panelTop + panelHeight + 2, 0xF010141C);
        graphics.fill(left, panelTop, left + BUTTON_WIDTH, panelTop + panelHeight, 0xE0202834);
        if (names.isEmpty()) {
            graphics.drawString(this.font,
                    Component.translatable("gui.remote_strike.share.no_online_players"),
                    left + 4, panelTop + 4, 0xFFA0A0A0);
            return;
        }
        for (int i = 0; i < rows; i++) {
            int index = this.selectorScroll + i;
            if (index >= names.size()) {
                break;
            }
            int rowY = panelTop + 2 + i * SELECTOR_ROW_HEIGHT;
            boolean hover = mouseX >= left && mouseX <= left + BUTTON_WIDTH
                    && mouseY >= rowY && mouseY < rowY + SELECTOR_ROW_HEIGHT;
            if (hover) {
                graphics.fill(left, rowY, left + BUTTON_WIDTH, rowY + SELECTOR_ROW_HEIGHT, 0x8040A0FF);
            }
            graphics.drawString(this.font, names.get(index), left + 4, rowY + 2,
                    hover ? 0xFFFFFFFF : 0xFFD8E8F8);
        }
        if (names.size() > maxRows) {
            String scrollInfo = (this.selectorScroll + 1) + "-" + (this.selectorScroll + rows)
                    + " / " + names.size();
            graphics.drawString(this.font, scrollInfo,
                    left + BUTTON_WIDTH - 4 - this.font.width(scrollInfo), panelTop + panelHeight - 10,
                    0xFF90A0B0);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.selectorOpen && button == 0) {
            int left = contentLeft();
            List<String> names = onlineNames();
            int maxRows = selectorMaxRows();
            int rows = Math.min(names.size(), maxRows);
            int panelTop = selectorPanelTop() + 2;
            int panelBottom = panelTop + Math.max(1, rows) * SELECTOR_ROW_HEIGHT;
            if (mouseX >= left && mouseX <= left + BUTTON_WIDTH
                    && mouseY >= panelTop && mouseY < panelBottom) {
                this.selectorScroll = Math.max(0, Math.min(this.selectorScroll, Math.max(0, names.size() - maxRows)));
                int row = (int) ((mouseY - panelTop) / SELECTOR_ROW_HEIGHT);
                int index = this.selectorScroll + row;
                if (index >= 0 && index < names.size()) {
                    String chosen = names.get(index);
                    this.playerIdBox.setValue(chosen);
                    this.playerIdBox.setCursorPosition(chosen.length());
                    this.playerIdBox.setHighlightPos(chosen.length());
                    this.selectorOpen = false;
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollDelta) {
        if (this.selectorOpen) {
            int left = contentLeft();
            int panelTop = selectorPanelTop();
            List<String> names = onlineNames();
            int maxRows = selectorMaxRows();
            int rows = Math.min(names.size(), maxRows);
            int panelBottom = panelTop + Math.max(1, rows) * SELECTOR_ROW_HEIGHT + 4;
            if (mouseX >= left && mouseX <= left + BUTTON_WIDTH && mouseY >= panelTop && mouseY < panelBottom) {
                int maxScroll = Math.max(0, names.size() - maxRows);
                this.selectorScroll = Math.max(0, Math.min(maxScroll,
                        this.selectorScroll - (int) Math.signum(scrollDelta)));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollDelta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_TAB && this.playerIdBox != null && this.playerIdBox.isFocused()) {
            this.cycleCompletion();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && this.selectorOpen) {
            this.selectorOpen = false;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new MarkedTargetsScreen());
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
