package net.watchandsee.sehitlersmpmod.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.nio.charset.StandardCharsets;

/**
 * Client mod for Minecraft 1.20 - 1.20.4 (legacy plugin messaging API).
 */
public class SehitlerModClient implements ClientModInitializer {
    private static final ResourceLocation CHANNEL = new ResourceLocation("sehitlersmp", "mods");
    private static boolean sent = false;

    @Override
    public void onInitializeClient() {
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
        FriendlyByteBuf buffer = PacketByteBufs.create();
        buffer.writeBytes(payload.getBytes(StandardCharsets.UTF_8));
        ClientPlayNetworking.send(CHANNEL, buffer);
    }
}
