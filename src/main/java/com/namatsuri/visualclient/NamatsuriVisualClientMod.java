package com.namatsuri.visualclient;

import com.namatsuri.visualclient.config.VisualClientConfig;
import com.namatsuri.visualclient.network.ClientVisualNetwork;
import com.namatsuri.visualclient.visual.ClientVisualRenderer;
import com.namatsuri.visualclient.visual.ClientVisualState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Namatsuri Visual Client - NeoForge 1.21.1 クライアント側専用ビジュアル演出 MOD。
 * サーバー側 MOD (namatsuri_discord) のオプショナルパケットを受信してリッチな演出を描画します。
 */
@Mod(value = NamatsuriVisualClientMod.MODID, dist = Dist.CLIENT)
public final class NamatsuriVisualClientMod {
    public static final String MODID = "namatsuri_visual_client";

    public NamatsuriVisualClientMod(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.CLIENT, VisualClientConfig.SPEC);
        modEventBus.addListener(ClientVisualNetwork::registerPayloads);
        modEventBus.addListener(ClientVisualRenderer::registerGuiLayers);
        NeoForge.EVENT_BUS.addListener(this::onClientLogout);
    }

    private void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientVisualState.getInstance().clearAll();
    }
}
