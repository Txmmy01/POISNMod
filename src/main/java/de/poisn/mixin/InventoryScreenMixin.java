package de.poisn.mixin;

import de.poisn.PoisnCalculatorScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {
    @Shadow
    protected abstract <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget);

    @Shadow
    protected int width;

    @Shadow
    protected int height;

    @Inject(method = "init", at = @At("TAIL"))
    private void poisn$addCalculatorButton(CallbackInfo ci) {
        int x = Math.min(width - 24, width / 2 + 92);
        int y = Math.max(4, height / 2 - 82);
        Screen inventory = (Screen) (Object) this;
        addRenderableWidget(Button.builder(Component.literal("▦"),
                        button -> Minecraft.getInstance().gui.setScreen(new PoisnCalculatorScreen(inventory)))
                .bounds(x, y, 20, 20).build());
    }
}
