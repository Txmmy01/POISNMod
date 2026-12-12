package de.poisn;

public final class ClearWaterModule {
    private static boolean enabled;

    private ClearWaterModule() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle() {
        enabled = !enabled;
    }
}
