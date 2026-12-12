package de.poisn;

public final class NoPumpkinOverlayModule {
    private static boolean enabled;

    private NoPumpkinOverlayModule() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle() {
        enabled = !enabled;
    }
}
