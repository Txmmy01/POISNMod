package de.poisn;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class PoisnClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("poisnmod", "main")
    );

    private static final KeyMapping OPEN_MENU = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.poisnmod.open_menu", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY)
    );

    private static final KeyMapping OPEN_CALCULATOR = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.poisnmod.open_calculator", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_KP_ADD, CATEGORY)
    );

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof InventoryScreen) {
                int x = Math.min(scaledWidth - 24, scaledWidth / 2 + 92);
                int y = Math.max(4, scaledHeight / 2 - 82);
                screen.addRenderableWidget(Button.builder(Component.literal("▦"),
                                button -> client.setScreen(new PoisnCalculatorScreen(screen)))
                        .bounds(x, y, 20, 20).build());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_MENU.consumeClick()) {
                if (client.player != null) client.setScreen(new PoisnScreen());
            }
            while (OPEN_CALCULATOR.consumeClick()) {
                if (client.player != null) client.setScreen(new PoisnCalculatorScreen());
            }
        });
    }
}
