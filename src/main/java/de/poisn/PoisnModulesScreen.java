package de.poisn;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PoisnModulesScreen extends Screen {
    private static final int PANEL = 0xF0101511;
    private static final int BORDER = 0xFF75D62A;
    private static final int TEXT = 0xFFF0F5EC;
    private static final int MUTED = 0xFF9BAA96;

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    public PoisnModulesScreen() {
        super(Component.translatable("screen.poisnmod.modules"));
    }

    @Override
    protected void init() {
        panelWidth = Math.max(190, Math.min(360, width - 24));
        panelHeight = Math.min(230, height - 20);
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        int buttonWidth = Math.min(280, panelWidth - 32);
        int buttonLeft = (width - buttonWidth) / 2;
        int buttonTop = panelTop + 58;
        int gap = 8;
        int buttonHeight = 20;

        addRenderableWidget(Button.builder(fullbrightLabel(), button -> {
            PoisnModules.toggleFullbright(minecraft);
            rebuildWidgets();
        }).bounds(buttonLeft, buttonTop, buttonWidth, buttonHeight).build());

        addRenderableWidget(Button.builder(clearWaterLabel(), button -> {
            PoisnModules.toggleClearWater();
            rebuildWidgets();
        }).bounds(buttonLeft, buttonTop + buttonHeight + gap, buttonWidth, buttonHeight).build());

        addRenderableWidget(Button.builder(clearLavaLabel(), button -> {
            PoisnModules.toggleClearLava();
            rebuildWidgets();
        }).bounds(buttonLeft, buttonTop + (buttonHeight + gap) * 2, buttonWidth, buttonHeight).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.back"),
                button -> minecraft.gui.setScreen(new PoisnScreen()))
                .bounds(buttonLeft, buttonTop + (buttonHeight + gap) * 3, buttonWidth, buttonHeight).build());
    }

    private Component fullbrightLabel() {
        return Component.translatable("screen.poisnmod.fullbright")
                .append(Component.literal(PoisnModules.isFullbright() ? " [ON]" : " [OFF]"));
    }

    private Component clearWaterLabel() {
        return Component.translatable("screen.poisnmod.clear_water")
                .append(Component.literal(PoisnModules.isClearWater() ? " [ON]" : " [OFF]"));
    }

    private Component clearLavaLabel() {
        return Component.translatable("screen.poisnmod.clear_lava")
                .append(Component.literal(PoisnModules.isClearLava() ? " [ON]" : " [OFF]"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.fill(panelLeft - 1, panelTop - 1, panelLeft + panelWidth + 1,
                panelTop + panelHeight + 1, BORDER);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth,
                panelTop + panelHeight, PANEL);
        graphics.centeredText(font, "POISN MODULES", width / 2, panelTop + 17, TEXT);
        graphics.centeredText(font, Component.translatable("screen.poisnmod.modules_hint"),
                width / 2, panelTop + 34, MUTED);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(new PoisnScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
