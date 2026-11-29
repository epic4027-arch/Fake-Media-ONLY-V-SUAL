package com.yajobs.mediarank;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

public class MediaRankMod implements ClientModInitializer {
    public static final String MOD_ID = "mediarank";
    public static final Identifier MEDIA_ICON = Identifier.of(MOD_ID, "textures/gui/media_icon.png");

    public record SyncPayload(UUID playerUuid, boolean enabled) implements CustomPayload {
        public static final Id<SyncPayload> ID = new Id<>(Identifier.of(MOD_ID, "sync"));
        public static final PacketCodec<RegistryByteBuf, SyncPayload> CODEC = PacketCodec.of(
                (value, buf) -> {
                    buf.writeUuid(value.playerUuid);
                    buf.writeBoolean(value.enabled);
                },
                buf -> new SyncPayload(buf.readUuid(), buf.readBoolean())
        );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    @Override
    public void onInitializeClient() {
        PayloadTypeRegistry.playC2S().register(SyncPayload.ID, SyncPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(SyncPayload.ID, SyncPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(SyncPayload.ID, (payload, context) ->
                context.client().execute(() -> MediaRankState.setRemoteState(payload.playerUuid(), payload.enabled()))
        );

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            MediaRankState.clearRemote();
            syncCurrentState(client);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> MediaRankState.clearRemote());
    }

    public static void syncCurrentState(MinecraftClient client) {
        if (client.player == null || client.getNetworkHandler() == null) return;
        UUID uuid = client.player.getUuid();
        boolean enabled = MediaRankState.isMediaRankEnabled();
        MediaRankState.setRemoteState(uuid, enabled);

        if (ClientPlayNetworking.canSend(SyncPayload.ID)) {
            ClientPlayNetworking.send(new SyncPayload(uuid, enabled));
        }
    }
}
