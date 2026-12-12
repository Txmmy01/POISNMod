package de.poisn;

import net.minecraft.client.Minecraft;

public final class PoisnModules {
    private static boolean fullbright;
    private static boolean clearWater;
    private static boolean clearLava;
    private static double previousGamma = 0.5;
    private static boolean gammaCaptured;

    private PoisnModules() {
    }

    public static boolean isFullbright() {
        return fullbright;
    }

    public static boolean isClearWater() {
        return clearWater;
    }

    public static boolean isClearLava() {
        return clearLava;
    }

    public static void toggleFullbright(Minecraft client) {
        if (client == null) return;
        if (!fullbright) {
            previousGamma = client.options.gamma().get();
            gammaCaptured = true;
            fullbright = true;
            client.options.gamma().set(1.0);
        } else {
            fullbright = false;
            restoreGamma(client);
        }
    }

    public static void toggleClearWater() {
        clearWater = !clearWater;
    }

    public static void toggleClearLava() {
        clearLava = !clearLava;
    }

    public static void onClientTick(Minecraft client) {
        if (fullbright && client.player != null) {
            client.options.gamma().set(1.0);
        } else if (fullbright && client.player == null) {
            fullbright = false;
            restoreGamma(client);
        }
    }

    private static void restoreGamma(Minecraft client) {
        if (gammaCaptured) {
            client.options.gamma().set(previousGamma);
            gammaCaptured = false;
        }
    }
}
