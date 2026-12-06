package com.namatsuri.visualclient.config;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * クライアント側ビジュアル演出 MOD の設定 (config/namatsuri_visual_client-client.toml)。
 */
public final class VisualClientConfig {
    public static final VisualClientConfig INSTANCE;
    public static final ModConfigSpec SPEC;

    static {
        Pair<VisualClientConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(VisualClientConfig::new);
        INSTANCE = pair.getLeft();
        SPEC = pair.getRight();
    }

    public final ModConfigSpec.BooleanValue masterEnabled;
    public final ModConfigSpec.BooleanValue enableStartBanner;
    public final ModConfigSpec.BooleanValue enableEventHud;
    public final ModConfigSpec.BooleanValue enableWelcomeToast;
    public final ModConfigSpec.BooleanValue enableTeleportFlash;
    public final ModConfigSpec.BooleanValue enableParticlesAndSounds;
    public final ModConfigSpec.ConfigValue<String> hudPosition;
    public final ModConfigSpec.DoubleValue hudOpacity;
    public final ModConfigSpec.DoubleValue hudScale;

    private VisualClientConfig(ModConfigSpec.Builder builder) {
        builder.comment("クライアント側ビジュアル演出設定").push("visual");
        masterEnabled = builder
                .comment("すべてのクライアント側ビジュアル演出を有効にするか")
                .define("masterEnabled", true);
        enableStartBanner = builder
                .comment("/start 時のシネマティックバナー演出を有効にするか")
                .define("enableStartBanner", true);
        enableEventHud = builder
                .comment("イベント開催中のカスタムHUDカードを表示するか")
                .define("enableEventHud", true);
        enableWelcomeToast = builder
                .comment("入室時のウェルカムトースト演出を表示するか")
                .define("enableWelcomeToast", true);
        enableTeleportFlash = builder
                .comment("ランダムTP時の画面フラッシュ演出を有効にするか")
                .define("enableTeleportFlash", true);
        enableParticlesAndSounds = builder
                .comment("演出時のクライアント側パーティクル・効果音を有効にするか")
                .define("enableParticlesAndSounds", true);
        hudPosition = builder
                .comment("カスタムHUDカードの表示位置 (MIDDLE_RIGHT, MIDDLE_LEFT, TOP_RIGHT, TOP_LEFT, TOP_CENTER)")
                .define("hudPosition", "MIDDLE_RIGHT");
        hudOpacity = builder
                .comment("カスタムHUDカードの背景不透明度 (0.2〜1.0)")
                .defineInRange("hudOpacity", 0.78, 0.2, 1.0);
        hudScale = builder
                .comment("カスタムHUD・演出UIの表示スケール（小さめ推奨: 0.75）")
                .defineInRange("hudScale", 0.75, 0.5, 1.2);
        builder.pop();
    }
}
