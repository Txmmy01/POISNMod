package de.poisn;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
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

    private static final KeyMapping STOP_SELL_MACRO = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.poisnmod.stop_sell_macro", InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_END, CATEGORY)
    );

    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STOPPING.register(PoisnModules::onClientStopping);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            PoisnSellMacro.tick(client);
            PoisnModules.onClientTick(client);

            if (client.player != null && GLFW.glfwGetKey(client.getWindow().handle(),
                    GLFW.GLFW_KEY_END) == GLFW.GLFW_PRESS) {
                PoisnSellMacro.stop();
            }

            while (OPEN_MENU.consumeClick()) {
                if (client.player != null) client.gui.setScreen(new PoisnScreen());
            }
            while (OPEN_CALCULATOR.consumeClick()) {
                if (client.player != null) client.gui.setScreen(new PoisnCalculatorScreen());
            }
            while (STOP_SELL_MACRO.consumeClick()) {
                PoisnSellMacro.stop();
            }
        });
    }
}
