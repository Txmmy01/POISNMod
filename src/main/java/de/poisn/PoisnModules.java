package de.poisn;

import net.minecraft.client.Minecraft;

public final class PoisnModules {
    private PoisnModules() {
    }

    public static boolean isFullbright() {
        return FullbrightModule.isEnabled();
    }

    public static boolean isClearWater() {
        return ClearWaterModule.isEnabled();
    }

    public static boolean isClearLava() {
        return ClearLavaModule.isEnabled();
    }

    public static boolean isNoPumpkinOverlay() {
        return NoPumpkinOverlayModule.isEnabled();
    }

    public static void toggleFullbright(Minecraft client) {
        FullbrightModule.toggle(client);
    }

    public static void toggleClearWater() {
        ClearWaterModule.toggle();
    }

    public static void toggleClearLava() {
        ClearLavaModule.toggle();
    }

    public static void toggleNoPumpkinOverlay() {
        NoPumpkinOverlayModule.toggle();
    }

    public static void onClientTick(Minecraft client) {
        FullbrightModule.onClientTick(client);
    }
}
