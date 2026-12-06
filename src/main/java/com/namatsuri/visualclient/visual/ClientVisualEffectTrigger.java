package com.namatsuri.visualclient.visual;

import com.namatsuri.visualclient.config.VisualClientConfig;
import com.namatsuri.visualclient.network.VisualHudStatePayload;
import com.namatsuri.visualclient.network.VisualTriggerPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * サーバーから受信した演出トリガーを解釈し、クライアント側の視覚・音響エフェクトを発火するハンドラ。
 */
public final class ClientVisualEffectTrigger {
    private static final Logger LOGGER = LoggerFactory.getLogger(ClientVisualEffectTrigger.class);

    private ClientVisualEffectTrigger() {
    }

    public static void handleTrigger(VisualTriggerPayload payload) {
        if (payload == null || !VisualClientConfig.SPEC.isLoaded() || !VisualClientConfig.INSTANCE.masterEnabled.get()) {
            return;
        }
        try {
            VisualClientConfig cfg = VisualClientConfig.INSTANCE;
            ClientVisualState state = ClientVisualState.getInstance();
            long durationMs = Math.max(10, payload.durationTicks()) * 50L;
            boolean doFx = payload.playEffects() && cfg.enableParticlesAndSounds.get();

            switch (payload.eventType()) {
                case VisualTriggerPayload.EVENT_START -> {
                    if (cfg.enableStartBanner.get()) {
                        state.showBanner(payload.title(), payload.subtitle(), payload.accentColorRgb(), durationMs);
                    }
                    if (doFx) {
                        playClientSound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.9f, 1.0f);
                        spawnRingParticles(ParticleTypes.END_ROD, 28, 1.6);
                        spawnRingParticles(ParticleTypes.FIREWORK, 16, 1.2);
                    }
                }
                case VisualTriggerPayload.EVENT_TELEPORT_FLASH -> {
                    if (cfg.enableTeleportFlash.get()) {
                        state.showFlash(payload.accentColorRgb(), durationMs);
                    }
                    if (doFx) {
                        playClientSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f, 1.2f);
                        spawnRingParticles(ParticleTypes.PORTAL, 24, 1.0);
                    }
                }
                case VisualTriggerPayload.EVENT_WELCOME, VisualTriggerPayload.EVENT_FIRST_WELCOME -> {
                    boolean firstJoin = VisualTriggerPayload.EVENT_FIRST_WELCOME.equals(payload.eventType());
                    if (cfg.enableWelcomeToast.get()) {
                        state.showToast(payload.title(), payload.subtitle(), payload.accentColorRgb(), firstJoin, durationMs);
                    }
                    if (doFx) {
                        playClientSound(firstJoin ? SoundEvents.PLAYER_LEVELUP : SoundEvents.EXPERIENCE_ORB_PICKUP, 0.75f, 1.1f);
                        spawnRingParticles(ParticleTypes.HAPPY_VILLAGER, firstJoin ? 24 : 12, 1.1);
                    }
                }
                case VisualTriggerPayload.EVENT_STOP -> state.clearHud();
                case "pchest_hover" -> {
                    boolean isOwner = "OWNER".equalsIgnoreCase(payload.subtitle());
                    state.showPrivateChestHover(payload.title(), isOwner, durationMs);
                }
                default -> {
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to handle visual trigger {}: {}", payload.eventType(), e.getMessage());
        }
    }

    public static void handleHudState(VisualHudStatePayload payload) {
        if (payload == null || !VisualClientConfig.SPEC.isLoaded() || !VisualClientConfig.INSTANCE.masterEnabled.get()) {
            return;
        }
        try {
            ClientVisualState.getInstance().updateHud(new ClientVisualState.HudState(
                    payload.active(),
                    payload.headerTitle(),
                    payload.statusBadge(),
                    payload.onlinePlayers(),
                    payload.maxPlayers(),
                    payload.elapsedSeconds(),
                    payload.lines(),
                    payload.accentColorRgb()
            ));
        } catch (Exception e) {
            LOGGER.warn("Failed to update visual HUD state: {}", e.getMessage());
        }
    }

    private static void playClientSound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player != null) {
            player.playSound(sound, volume, pitch);
        }
    }

    private static void spawnRingParticles(ParticleOptions particle, int count, double radius) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (mc.level == null || player == null) {
            return;
        }
        RandomSource random = mc.level.getRandom();
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count;
            double x = player.getX() + Math.cos(angle) * radius;
            double y = player.getY() + 0.8 + random.nextDouble() * 1.2;
            double z = player.getZ() + Math.sin(angle) * radius;
            mc.level.addParticle(particle, x, y, z, 0.0, 0.06, 0.0);
        }
    }
}
