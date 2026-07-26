package com.sodiumfix;

import dev.kir.cubeswithoutborders.client.FullscreenManager;
import dev.kir.cubeswithoutborders.client.FullscreenMode;
import net.minecraft.client.MinecraftClient;

public final class BorderlessFixer {
    private static final long STEP_DELAY_MS = 1_200L;

    private BorderlessFixer() {
    }

    public static void runFixIfNeeded(MinecraftClient client) {
        FullscreenManager manager = getFullscreenManager(client);
        if (manager == null) {
            SodiumFullscreenFix.LOGGER.warn("[SodiumFullscreenFix] Cubes Without Borders was not detected; skipping");
            return;
        }

        FullscreenMode currentMode = manager.getFullscreenMode();
        SodiumFullscreenFix.LOGGER.info("[SodiumFullscreenFix] Current fullscreen mode: {}", currentMode);
        if (currentMode != FullscreenMode.BORDERLESS) {
            SodiumFullscreenFix.LOGGER.info("[SodiumFullscreenFix] Not in BORDERLESS mode; no fix needed");
            return;
        }

        SodiumFullscreenFix.LOGGER.info("[SodiumFullscreenFix] Reapplying BORDERLESS mode");
        client.execute(() -> manager.setFullscreenMode(FullscreenMode.OFF));

        Thread restoreThread = new Thread(() -> {
            try {
                Thread.sleep(STEP_DELAY_MS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            }

            client.execute(() -> {
                manager.setFullscreenMode(FullscreenMode.BORDERLESS);
                SodiumFullscreenFix.LOGGER.info("[SodiumFullscreenFix] BORDERLESS mode restored");
            });
        }, "SodiumFullscreenFix-Restore");
        restoreThread.setDaemon(true);
        restoreThread.start();
    }

    private static FullscreenManager getFullscreenManager(MinecraftClient client) {
        try {
            return (FullscreenManager) (Object) client.getWindow();
        } catch (ClassCastException exception) {
            return null;
        }
    }
}
