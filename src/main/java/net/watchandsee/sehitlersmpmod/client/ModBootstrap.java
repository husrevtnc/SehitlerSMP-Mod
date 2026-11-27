package net.watchandsee.sehitlersmpmod.client;

import net.fabricmc.api.ClientModInitializer;

/**
 * Safe entry point. Fabric API is optional: when it is missing the game must
 * still start, we simply cannot report the mod list to the server.
 *
 * All Fabric API / Minecraft references live in ModPayloadSender, which is
 * loaded reflectively only when Fabric API is present. This avoids
 * NoClassDefFoundError during class loading on modpacks without Fabric API.
 */
public class ModBootstrap implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        try {
            Class.forName("net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking");
            Class<?> sender = Class.forName(
                    "net.watchandsee.sehitlersmpmod.client.ModPayloadSender");
            ((ClientModInitializer) sender.getDeclaredConstructor().newInstance())
                    .onInitializeClient();
        } catch (Throwable t) {
            System.out.println("[SehitlerSMP] Fabric API bulunamadi; mod listesi"
                    + " sunucuya gonderilmeyecek. Lutfen Fabric API kurun.");
        }
    }
}
