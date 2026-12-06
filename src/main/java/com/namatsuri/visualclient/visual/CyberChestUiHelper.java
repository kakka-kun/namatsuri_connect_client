package com.namatsuri.visualclient.visual;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;

/**
 * /event mode・/event menu・各種設定チェストUIをサイバーチックに描画するヘルパー。
 * ・インベントリ領域は非表示
 * ・mode は黄色 (#FFD700)、menu と関連設定は水色 (#00E5FF) のネオン枠
 * ・選択(ホバー)中のスロットを少し大きめ (1.25x) に強調表示
 */
public final class CyberChestUiHelper {
    public enum CyberUiType {
        NONE(0),
        MODE_YELLOW(0xFFFFD700),
        MENU_CYAN(0xFF00E5FF);

        public final int accentArgb;

        CyberUiType(int accentArgb) {
            this.accentArgb = accentArgb;
        }
    }

    private CyberChestUiHelper() {
    }

    public static CyberUiType classify(AbstractContainerScreen<?> screen) {
        if (!(screen instanceof ContainerScreen)) {
            return CyberUiType.NONE;
        }
        String title = screen.getTitle().getString();
        if (title == null || title.isBlank()) {
            return CyberUiType.NONE;
        }
        if (title.contains("参加モード") || title.contains("モード選択")) {
            return CyberUiType.MODE_YELLOW;
        }
        if (title.contains("交流会")
                || title.contains("全機能")
                || title.contains("TOML設定")
                || title.contains("ボス戦設定")
                || title.contains("ボス報酬")
                || title.contains("プリセット")
                || title.contains("スタート地点")
                || title.contains("[start]")
                || title.contains("[sleep_vote]")
                || title.contains("[welcome]")
                || title.contains("[tab]")
                || title.contains("[ime]")
                || title.contains("[home]")
                || title.contains("[visual_bridge]")
                || title.contains("[analytics]")
                || title.contains("[discord")
                || title.contains("[mowzies")) {
            return CyberUiType.MENU_CYAN;
        }
        return CyberUiType.NONE;
    }

    public static void renderCyberChestBg(GuiGraphics g, ContainerScreen screen, CyberUiType type, int leftPos, int topPos, int imageWidth) {
        int rows = screen.getMenu().getRowCount();
        int panelW = imageWidth;
        int panelH = 17 + rows * 18 + 10;
        int accent = type.accentArgb;
        int accentSoft = (0x44 << 24) | (accent & 0xFFFFFF);
        int accentDim = (0x88 << 24) | (accent & 0xFFFFFF);

        // メインのサイバーダークパネル（インベントリ部分は描画しない）
        g.fill(leftPos - 4, topPos - 4, leftPos + panelW + 4, topPos + panelH + 4, 0xD80A0D14);
        g.fill(leftPos, topPos, leftPos + panelW, topPos + 16, accentSoft);

        // 外枠ネオンボーダー
        g.fill(leftPos - 4, topPos - 4, leftPos + panelW + 4, topPos - 2, accent);
        g.fill(leftPos - 4, topPos + panelH + 2, leftPos + panelW + 4, topPos + panelH + 4, accent);
        g.fill(leftPos - 4, topPos - 4, leftPos - 2, topPos + panelH + 4, accent);
        g.fill(leftPos + panelW + 2, topPos - 4, leftPos + panelW + 4, topPos + panelH + 4, accent);

        // コーナーL字サイバーアクセント
        int cLen = 10;
        g.fill(leftPos - 6, topPos - 6, leftPos - 6 + cLen, topPos - 5, accent);
        g.fill(leftPos - 6, topPos - 6, leftPos - 5, topPos - 6 + cLen, accent);
        g.fill(leftPos + panelW + 6 - cLen, topPos - 6, leftPos + panelW + 6, topPos - 5, accent);
        g.fill(leftPos + panelW + 5, topPos - 6, leftPos + panelW + 6, topPos - 6 + cLen, accent);

        // 各スロットのサイバー枠線
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < 9; c++) {
                int sx = leftPos + 7 + c * 18;
                int sy = topPos + 17 + r * 18;
                g.fill(sx, sy, sx + 18, sy + 18, 0x66121826);
                g.fill(sx, sy, sx + 18, sy + 1, accentDim & 0x33FFFFFF);
                g.fill(sx, sy, sx + 1, sy + 18, accentDim & 0x33FFFFFF);
            }
        }
    }

    public static void renderCyberLabels(GuiGraphics g, Font font, Component title, CyberUiType type) {
        g.drawString(font, title, 8, 5, type.accentArgb, true);
    }

    public static void renderHoveredSlotHighlight(GuiGraphics g, Slot slot, CyberUiType type) {
        int sx = slot.x - 1;
        int sy = slot.y - 1;
        int accent = type.accentArgb;
        g.fill(sx, sy, sx + 18, sy + 18, (0x38 << 24) | (accent & 0xFFFFFF));
        g.fill(sx, sy, sx + 18, sy + 1, accent);
        g.fill(sx, sy + 17, sx + 18, sy + 18, accent);
        g.fill(sx, sy, sx + 1, sy + 18, accent);
        g.fill(sx + 17, sy, sx + 18, sy + 18, accent);
    }
}
