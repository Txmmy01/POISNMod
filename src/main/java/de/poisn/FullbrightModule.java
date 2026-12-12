package de.poisn;

import net.minecraft.client.Minecraft;

public final class FullbrightModule {
    private static boolean enabled;
    private static double previousGamma = 0.5;
    private static boolean gammaCaptured;

    private FullbrightModule() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle(Minecraft client) {
        if (client == null) return;
        if (!enabled) {
            previousGamma = client.options.gamma().get();
            gammaCaptured = true;
            enabled = true;
            client.options.gamma().set(1.0);
        } else {
            enabled = false;
            restoreGamma(client);
        }
    }

    public static void onClientTick(Minecraft client) {
        if (enabled && client.player != null) {
            client.options.gamma().set(1.0);
        } else if (enabled && client.player == null) {
            enabled = false;
            restoreGamma(client);
        }
    }

    public static void onClientStopping(Minecraft client) {
        enabled = false;
        restoreGamma(client);
    }

    private static void restoreGamma(Minecraft client) {
        if (gammaCaptured && client != null) {
            client.options.gamma().set(previousGamma);
            gammaCaptured = false;
        }
    }
}
