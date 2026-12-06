package com.namatsuri.visualclient.visual;

import java.util.List;

/**
 * クライアント側で描画するシネマティック演出・HUDの状態を保持するストア。
 */
public final class ClientVisualState {
    private static final ClientVisualState INSTANCE = new ClientVisualState();

    public record BannerState(String title, String subtitle, int accentRgb, long startedAtMs, long durationMs) {
        public float progress(long nowMs) {
            return durationMs <= 0 ? 1.0f : Math.clamp((nowMs - startedAtMs) / (float) durationMs, 0.0f, 1.0f);
        }

        public boolean isAlive(long nowMs) {
            return nowMs - startedAtMs < durationMs;
        }
    }

    public record ToastState(String title, String subtitle, int accentRgb, boolean firstJoin, long startedAtMs, long durationMs) {
        public float progress(long nowMs) {
            return durationMs <= 0 ? 1.0f : Math.clamp((nowMs - startedAtMs) / (float) durationMs, 0.0f, 1.0f);
        }

        public boolean isAlive(long nowMs) {
            return nowMs - startedAtMs < durationMs;
        }
    }

    public record FlashState(int accentRgb, long startedAtMs, long durationMs) {
        public float progress(long nowMs) {
            return durationMs <= 0 ? 1.0f : Math.clamp((nowMs - startedAtMs) / (float) durationMs, 0.0f, 1.0f);
        }

        public boolean isAlive(long nowMs) {
            return nowMs - startedAtMs < durationMs;
        }
    }

    public record HudState(
            boolean active,
            String headerTitle,
            String statusBadge,
            int onlinePlayers,
            int maxPlayers,
            long elapsedSeconds,
            List<String> lines,
            int accentRgb
    ) {
    }

    public record PrivateChestHoverState(String ownerName, boolean isOwner, long expiresAtMs) {
        public boolean isAlive(long nowMs) {
            return nowMs < expiresAtMs;
        }
    }

    private volatile BannerState banner;
    private volatile ToastState toast;
    private volatile FlashState flash;
    private volatile PrivateChestHoverState privateChestHover;
    private volatile HudState hud = new HudState(false, "", "", 0, 0, 0L, List.of(), 0xFFD700);

    private ClientVisualState() {
    }

    public static ClientVisualState getInstance() {
        return INSTANCE;
    }

    public void showBanner(String title, String subtitle, int accentRgb, long durationMs) {
        this.banner = new BannerState(title, subtitle, accentRgb, System.currentTimeMillis(), Math.max(500L, durationMs));
    }

    public void showToast(String title, String subtitle, int accentRgb, boolean firstJoin, long durationMs) {
        this.toast = new ToastState(title, subtitle, accentRgb, firstJoin, System.currentTimeMillis(), Math.max(500L, durationMs));
    }

    public void showFlash(int accentRgb, long durationMs) {
        this.flash = new FlashState(accentRgb, System.currentTimeMillis(), Math.max(200L, durationMs));
    }

    public void showPrivateChestHover(String ownerName, boolean isOwner, long durationMs) {
        this.privateChestHover = new PrivateChestHoverState(
                ownerName == null ? "" : ownerName,
                isOwner,
                System.currentTimeMillis() + Math.max(250L, durationMs)
        );
    }

    public PrivateChestHoverState getPrivateChestHover() {
        return privateChestHover;
    }

    public void updateHud(HudState state) {
        this.hud = state;
    }

    public void clearHud() {
        this.hud = new HudState(false, "", "", 0, 0, 0L, List.of(), 0xFFD700);
    }

    public void clearAll() {
        this.banner = null;
        this.toast = null;
        this.flash = null;
        clearHud();
    }

    public BannerState getBanner() {
        return banner;
    }

    public ToastState getToast() {
        return toast;
    }

    public FlashState getFlash() {
        return flash;
    }

    public HudState getHud() {
        return hud;
    }
}
