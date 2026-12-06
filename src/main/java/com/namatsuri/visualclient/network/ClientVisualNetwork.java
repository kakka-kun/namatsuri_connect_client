package com.namatsuri.visualclient.network;

import com.namatsuri.visualclient.visual.ClientVisualEffectTrigger;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * クライアント側オプショナルチャネルの登録。
 * サーバー側に本MODがなくても接続エラーを起こしません。
 */
public final class ClientVisualNetwork {
    private ClientVisualNetwork() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToClient(
                VisualTriggerPayload.TYPE,
                VisualTriggerPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> ClientVisualEffectTrigger.handleTrigger(payload))
        );
        registrar.playToClient(
                VisualHudStatePayload.TYPE,
                VisualHudStatePayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> ClientVisualEffectTrigger.handleHudState(payload))
        );
    }
}
