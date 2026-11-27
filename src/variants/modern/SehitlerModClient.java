package net.watchandsee.sehitlersmpmod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.nio.charset.StandardCharsets;

/**
 * Client mod for Minecraft 1.20.5 - 1.21.11 (CustomPacketPayload API).
 */
public class SehitlerModClient implements ClientModInitializer {
    private static boolean sent = false;

    public record ModsPayload(byte[] data) implements CustomPacketPayload {
        public static final Type<ModsPayload> TYPE = CustomPacketPayload.createType("sehitlersmp:mods");

        public static final StreamCodec<FriendlyByteBuf, ModsPayload> CODEC = StreamCodec.of(
                (buffer, payload) -> buffer.writeBytes(payload.data),
                buffer -> {
                    byte[] data = new byte[buffer.readableBytes()];
                    buffer.readBytes(data);
                    return new ModsPayload(data);
                }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    @Override
    public void onInitializeClient() {
        PayloadTypeRegistry.playC2S().register(ModsPayload.TYPE, ModsPayload.CODEC);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Reset on disconnect so the list is also sent after switching servers.
            if (client.player == null || client.getConnection() == null) {
                sent = false;
                return;
            }
            if (!sent) {
                sent = true;
                sendMods(client);
            }
        });
    }

    private static void sendMods(Minecraft client) {
        String payload = PayloadBuilder.build(client);
        ClientPlayNetworking.send(new ModsPayload(payload.getBytes(StandardCharsets.UTF_8)));
    }
}
