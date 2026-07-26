package com.sodiumfix;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

public final class SodiumFullscreenFix implements ClientModInitializer {
    public static final String MOD_ID = "sodium-fullscreen-fix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final long JOIN_DELAY_MS = 3_000L;
    private static String lastConnectedAddress;

    @Override
    public void onInitializeClient() {
        LOGGER.info("[SodiumFullscreenFix] Initialized for Minecraft 1.21.11 and Sodium 0.8.x");

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            String currentAddress = getServerAddress(client);
            LOGGER.info("[SodiumFullscreenFix] JOIN event. currentAddress={}, lastAddress={}",
                    currentAddress, lastConnectedAddress);

            if (currentAddress != null && currentAddress.equals(lastConnectedAddress)) {
                LOGGER.info("[SodiumFullscreenFix] Same server address; skipping sub-server switch");
                return;
            }

            lastConnectedAddress = currentAddress;
            LOGGER.info("[SodiumFullscreenFix] New server connection ({}); scheduling borderless fix", currentAddress);

            Thread worker = new Thread(() -> {
                try {
                    Thread.sleep(JOIN_DELAY_MS);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    return;
                }
                client.execute(() -> BorderlessFixer.runFixIfNeeded(client));
            }, "SodiumFullscreenFix-Worker");
            worker.setDaemon(true);
            worker.start();
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            LOGGER.info("[SodiumFullscreenFix] DISCONNECT event. Resetting tracked address (was: {})",
                    lastConnectedAddress);
            lastConnectedAddress = null;
        });
    }

    private static String getServerAddress(MinecraftClient client) {
        ServerInfo serverInfo = client.getCurrentServerEntry();
        if (serverInfo != null && serverInfo.address != null && !serverInfo.address.isBlank()) {
            return normalizeAddress(serverInfo.address);
        }

        if (client.getNetworkHandler() != null
                && client.getNetworkHandler().getConnection() != null
                && client.getNetworkHandler().getConnection().getAddress() != null) {
            return normalizeAddress(client.getNetworkHandler().getConnection().getAddress().toString());
        }
        return null;
    }

    private static String normalizeAddress(String address) {
        if (address == null) {
            return null;
        }
        return address.toLowerCase(Locale.ROOT)
                .replaceAll("^/+", "")
                .replaceAll(":25565$", "")
                .trim();
    }
}
