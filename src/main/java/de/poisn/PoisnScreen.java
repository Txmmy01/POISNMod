package de.poisn;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PoisnScreen extends Screen {
    private static final int PANEL = 0xF0101511;
    private static final int BORDER = 0xFF75D62A;
    private static final int TEXT = 0xFFF0F5EC;
    private static final int MUTED = 0xFF9BAA96;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    public PoisnScreen() {
        super(Component.literal("POISN"));
    }

    @Override
    protected void init() {
        panelWidth = Math.max(180, Math.min(420, width - 24));
        panelHeight = Math.max(170, Math.min(280, height - 20));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        int buttonWidth = Math.min(280, panelWidth - 32);
        int buttonLeft = (width - buttonWidth) / 2;
        int buttonTop = panelTop + Math.min(70, panelHeight / 3);
        int buttonHeight = 20;
        int gap = 7;

        addRenderableWidget(Button.builder(Component.translatable("screen.poisnmod.calculator"),
                button -> minecraft.gui.setScreen(new PoisnCalculatorScreen()))
                .bounds(buttonLeft, buttonTop, buttonWidth, buttonHeight).build());

        addRenderableWidget(Button.builder(Component.translatable("screen.poisnmod.modules"),
                button -> minecraft.gui.setScreen(new PoisnModulesScreen()))
                .bounds(buttonLeft, buttonTop + buttonHeight + gap, buttonWidth, buttonHeight).build());

        addRenderableWidget(Button.builder(Component.translatable("screen.poisnmod.sell_macro"),
                button -> {
                    PoisnSellMacro.start(minecraft);
                    onClose();
                }).bounds(buttonLeft, buttonTop + (buttonHeight + gap) * 2,
                buttonWidth, buttonHeight).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.close"),
                button -> onClose()).bounds(buttonLeft, buttonTop + (buttonHeight + gap) * 3,
                buttonWidth, buttonHeight).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(panelLeft - 1, panelTop - 1, panelLeft + panelWidth + 1,
                panelTop + panelHeight + 1, BORDER);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth,
                panelTop + panelHeight, PANEL);
        graphics.centeredText(font, "POISN UTILS", width / 2, panelTop + 17, TEXT);
        graphics.centeredText(font, Component.translatable("screen.poisnmod.subtitle"),
                width / 2, panelTop + 34, MUTED);
        graphics.centeredText(font, Component.translatable("screen.poisnmod.credits"),
                width / 2, panelTop + panelHeight - 16, MUTED);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
