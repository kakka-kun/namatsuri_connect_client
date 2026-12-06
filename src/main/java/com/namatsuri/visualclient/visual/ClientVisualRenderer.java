package com.namatsuri.visualclient.visual;

import com.namatsuri.visualclient.NamatsuriVisualClientMod;
import com.namatsuri.visualclient.config.VisualClientConfig;
import com.namatsuri.visualclient.util.ClientTextFormatUtil;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * NeoForge 1.21.1 の RegisterGuiLayersEvent に登録し、シネマティックバナー・トースト・HUDカードを描画するレンダラー。
 */
public final class ClientVisualRenderer {
    private static final Logger LOGGER = LoggerFactory.getLogger(ClientVisualRenderer.class);
    private static boolean loggedRenderError = false;

    private ClientVisualRenderer() {
    }

    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(
                VanillaGuiLayers.TITLE,
                ResourceLocation.fromNamespaceAndPath(NamatsuriVisualClientMod.MODID, "visual_overlay"),
                ClientVisualRenderer::render
        );
    }

    private static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.level == null || !VisualClientConfig.SPEC.isLoaded()) {
            return;
        }
        VisualClientConfig cfg = VisualClientConfig.INSTANCE;
        if (!cfg.masterEnabled.get()) {
            return;
        }

        try {
            long nowMs = System.currentTimeMillis();
            ClientVisualState state = ClientVisualState.getInstance();
            int width = guiGraphics.guiWidth();
            int height = guiGraphics.guiHeight();
            Font font = mc.font;

            if (cfg.enableTeleportFlash.get()) {
                renderFlash(guiGraphics, state.getFlash(), nowMs, width, height);
            }
            if (cfg.enableEventHud.get()) {
                renderEventHud(guiGraphics, font, state.getHud(), cfg, nowMs, width, height);
            }
            if (cfg.enableWelcomeToast.get()) {
                renderWelcomeToast(guiGraphics, font, state.getToast(), cfg, nowMs, width, height);
            }
            if (cfg.enableStartBanner.get()) {
                renderStartBanner(guiGraphics, font, state.getBanner(), nowMs, width, height);
            }
            renderPrivateChestHover(guiGraphics, font, state.getPrivateChestHover(), nowMs, width, height);
        } catch (Exception e) {
            if (!loggedRenderError) {
                loggedRenderError = true;
                LOGGER.error("Visual overlay render error (degrading safely): {}", e.getMessage(), e);
            }
        }
    }

    private static void renderFlash(GuiGraphics g, ClientVisualState.FlashState flash, long nowMs, int w, int h) {
        if (flash == null || !flash.isAlive(nowMs)) {
            return;
        }
        float t = flash.progress(nowMs);
        float alpha = (1.0f - t) * (1.0f - t) * 0.45f;
        int a = Math.clamp((int) (alpha * 255), 0, 255);
        int color = (a << 24) | (flash.accentRgb() & 0xFFFFFF);
        g.fill(0, 0, w, h, color);
    }

    private static void renderPrivateChestHover(GuiGraphics g, Font font, ClientVisualState.PrivateChestHoverState hover, long nowMs, int w, int h) {
        if (hover == null || !hover.isAlive(nowMs)) {
            return;
        }
        Component title = ClientTextFormatUtil.parse(hover.isOwner()
                ? "&6&l🔒 プライベートチェスト"
                : "&c&l🔒 プライベートチェスト");
        Component sub = ClientTextFormatUtil.parse(hover.isOwner()
                ? "&aあなたのチェスト &7(本人専用)"
                : "&e所有者: &f" + hover.ownerName() + " &7(開封・破壊不可)");

        int cardW = Math.max(150, Math.max(font.width(title), font.width(sub)) + 20);
        int cardH = 28;
        int x = (w - cardW) / 2;
        int y = h / 2 + 16;

        int accent = hover.isOwner() ? 0xFFFFD700 : 0xFFFF5555;
        g.fill(x, y, x + cardW, y + cardH, 0xB8101218);
        g.fill(x, y, x + 2, y + cardH, accent);
        g.fill(x, y, x + cardW, y + 1, 0x55FFFFFF);
        g.fill(x, y + cardH - 1, x + cardW, y + cardH, 0x55000000);

        g.drawCenteredString(font, title, w / 2, y + 4, 0xFFFFFFFF);
        g.drawCenteredString(font, sub, w / 2, y + 15, 0xFFDDDDDD);
    }

    private static void renderStartBanner(GuiGraphics g, Font font, ClientVisualState.BannerState banner, long nowMs, int w, int h) {
        if (banner == null || !banner.isAlive(nowMs)) {
            return;
        }
        float p = banner.progress(nowMs);
        float alpha = p < 0.15f ? (p / 0.15f) : (p > 0.8f ? (1.0f - p) / 0.2f : 1.0f);
        alpha = Math.clamp(alpha, 0.0f, 1.0f);
        int aBg = Math.clamp((int) (alpha * 170), 0, 255);
        int aAccent = Math.clamp((int) (alpha * 255), 0, 255);

        Component title = ClientTextFormatUtil.parse(banner.title());
        Component subtitle = ClientTextFormatUtil.parse(banner.subtitle());
        int cardW = Math.min(w - 32, Math.max(190, Math.max(font.width(title), font.width(subtitle)) + 44));
        int cardH = 44;
        int x = (w - cardW) / 2;
        int y = h / 2 - cardH / 2 - 10;

        g.fill(x, y, x + cardW, y + cardH, (aBg << 24) | 0x0E1018);
        int lineColor = (aAccent << 24) | (banner.accentRgb() & 0xFFFFFF);
        g.fill(x, y, x + cardW, y + 2, lineColor);
        g.fill(x, y + cardH - 2, x + cardW, y + cardH, lineColor);

        float titleScale = Math.min(1.25f, (cardW - 24.0f) / Math.max(1, font.width(title)));
        g.pose().pushPose();
        g.pose().translate(w / 2.0f, y + 9.0f, 0.0f);
        g.pose().scale(titleScale, titleScale, 1.0f);
        g.drawCenteredString(font, title, 0, 0, (aAccent << 24) | 0xFFFFFF);
        g.pose().popPose();

        if (!banner.subtitle().isBlank()) {
            g.drawCenteredString(font, subtitle, w / 2, y + 27, (aAccent << 24) | 0xE5E7EB);
        }
    }

    private static void renderWelcomeToast(GuiGraphics g, Font font, ClientVisualState.ToastState toast, VisualClientConfig cfg, long nowMs, int w, int h) {
        if (toast == null || !toast.isAlive(nowMs)) {
            return;
        }
        float p = toast.progress(nowMs);
        float slide = p < 0.15f ? (p / 0.15f) : (p > 0.85f ? (1.0f - p) / 0.15f : 1.0f);
        slide = Math.clamp(slide, 0.0f, 1.0f);

        float scale = Math.min(0.8f, cfg.hudScale.get().floatValue());
        Component title = ClientTextFormatUtil.parse(toast.title());
        Component subtitle = ClientTextFormatUtil.parse(toast.subtitle());
        int cardW = Math.max(150, Math.max(font.width(title), font.width(subtitle)) + 20);
        int cardH = 30;
        float scaledW = cardW * scale;
        float scaledH = cardH * scale;
        float x = w - (scaledW + 6.0f) * slide;
        float y = h / 2.0f - scaledH - 36.0f;

        g.pose().pushPose();
        g.pose().translate(x, y, 0.0f);
        g.pose().scale(scale, scale, 1.0f);
        g.fill(0, 0, cardW, cardH, 0xCC12151F);
        g.fill(0, 0, 3, cardH, 0xFF000000 | (toast.accentRgb() & 0xFFFFFF));
        g.drawString(font, title, 8, 5, 0xFFFFFFFF, true);
        g.drawString(font, subtitle, 8, 16, 0xFFE5E7EB, true);
        g.pose().popPose();
    }

    private static void renderEventHud(GuiGraphics g, Font font, ClientVisualState.HudState hud, VisualClientConfig cfg, long nowMs, int w, int h) {
        if (hud == null || !hud.active()) {
            return;
        }
        float scale = cfg.hudScale.get().floatValue();
        Component header = ClientTextFormatUtil.parse(hud.headerTitle());
        String statsText = String.format("参加: %d / %d 人", hud.onlinePlayers(), hud.maxPlayers());

        int maxTextW = Math.max(font.width(header) + 18, font.width(statsText));
        List<String> lines = hud.lines() == null ? List.of() : hud.lines();
        for (String line : lines) {
            maxTextW = Math.max(maxTextW, font.width(ClientTextFormatUtil.parse(line)));
        }

        int cardW = Math.min(185, maxTextW + 14);
        int cardH = 27 + lines.size() * 10;
        float scaledW = cardW * scale;
        float scaledH = cardH * scale;

        String pos = cfg.hudPosition.get() == null ? "MIDDLE_RIGHT" : cfg.hudPosition.get().trim().toUpperCase();
        float x;
        float y;
        switch (pos) {
            case "MIDDLE_LEFT" -> {
                x = 6.0f;
                y = (h - scaledH) / 2.0f;
            }
            case "TOP_LEFT" -> {
                x = 8.0f;
                y = 8.0f;
            }
            case "TOP_CENTER" -> {
                x = (w - scaledW) / 2.0f;
                y = 8.0f;
            }
            case "TOP_RIGHT" -> {
                x = w - scaledW - 8.0f;
                y = 8.0f;
            }
            default -> {
                x = w - scaledW - 6.0f;
                y = (h - scaledH) / 2.0f;
            }
        }

        int bgAlpha = Math.clamp((int) (cfg.hudOpacity.get() * 255), 40, 255);
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0f);
        g.pose().scale(scale, scale, 1.0f);

        g.fill(0, 0, cardW, cardH, (bgAlpha << 24) | 0x10131C);
        g.fill(0, 0, 2, cardH, 0xFF000000 | (hud.accentRgb() & 0xFFFFFF));

        boolean pulse = (nowMs / 600L) % 2L == 0L;
        g.fill(6, 6, 10, 10, pulse ? 0xFF57F287 : 0xFF2ECC71);
        g.drawString(font, header, 13, 4, 0xFFFFFFFF, true);
        g.drawString(font, statsText, 6, 15, 0xFFE5E7EB, true);

        int lineY = 26;
        for (String line : lines) {
            g.drawString(font, ClientTextFormatUtil.parse(line), 6, lineY, 0xFFD1D5DB, true);
            lineY += 10;
        }
        g.pose().popPose();
    }
}
