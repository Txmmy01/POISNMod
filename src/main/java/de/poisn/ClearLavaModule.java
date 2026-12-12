package de.poisn;

public final class ClearLavaModule {
    private static boolean enabled;

    private ClearLavaModule() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void toggle() {
        enabled = !enabled;
    }
}
