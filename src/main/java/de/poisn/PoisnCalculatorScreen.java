package de.poisn;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PoisnCalculatorScreen extends Screen {
    private static final int PANEL = 0xF0101511;
    private static final int BORDER = 0xFF75D62A;
    private static final int TEXT = 0xFFF0F5EC;
    private static final int MUTED = 0xFF9BAA96;
    private final Screen returnScreen;
    private EditBox input;
    private String result = "";
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    public PoisnCalculatorScreen() {
        this(null);
    }

    public PoisnCalculatorScreen(Screen returnScreen) {
        super(Component.translatable("screen.poisnmod.calculator"));
        this.returnScreen = returnScreen;
    }

    @Override
    protected void init() {
        panelWidth = Math.max(210, Math.min(360, width - 20));
        panelHeight = Math.max(220, Math.min(310, height - 20));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        int innerLeft = panelLeft + 12;
        int innerWidth = panelWidth - 24;
        input = new EditBox(font, innerLeft, panelTop + 48, innerWidth, 20,
                Component.translatable("screen.poisnmod.expression"));
        input.setMaxLength(120);
        input.setHint(Component.translatable("screen.poisnmod.expression_hint"));
        addRenderableWidget(input);

        String[][] keys = {
                {"7", "8", "9", "÷"},
                {"4", "5", "6", "×"},
                {"1", "2", "3", "−"},
                {"0", ".", "(", "+"},
                {")", "⌫", "C", "="}
        };
        int gap = 3;
        int buttonWidth = (innerWidth - gap * 3) / 4;
        int buttonHeight = 18;
        int startY = panelTop + 82;
        for (int row = 0; row < keys.length; row++) {
            for (int col = 0; col < keys[row].length; col++) {
                String key = keys[row][col];
                int x = innerLeft + col * (buttonWidth + gap);
                int y = startY + row * (buttonHeight + gap);
                addRenderableWidget(Button.builder(Component.literal(key), button -> pressKey(key))
                        .bounds(x, y, buttonWidth, buttonHeight).build());
            }
        }

        int closeY = Math.min(panelTop + panelHeight - 26, startY + keys.length * (buttonHeight + gap) + 2);
        addRenderableWidget(Button.builder(Component.translatable("gui.back"), button -> onClose())
                .bounds(innerLeft, closeY, innerWidth, 20).build());
    }

    private void pressKey(String key) {
        switch (key) {
            case "C" -> {
                input.setValue("");
                result = "";
            }
            case "⌫" -> {
                String value = input.getValue();
                if (!value.isEmpty()) input.setValue(value.substring(0, value.length() - 1));
            }
            case "=" -> calculate();
            default -> {
                String value = input.getValue();
                if (value.length() < 120) input.setValue(value + key);
            }
        }
        setFocused(input);
    }

    private void calculate() {
        try {
            double value = new ExpressionParser(input.getValue().replace(",", ".")).parse();
            if (!Double.isFinite(value)) throw new ArithmeticException();
            result = " = " + String.format(java.util.Locale.ROOT, "%.10f", value)
                    .replaceAll("0+$", "").replaceAll("\\.$", "");
        } catch (RuntimeException exception) {
            result = Component.translatable("screen.poisnmod.invalid_expression").getString();
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(panelLeft - 1, panelTop - 1, panelLeft + panelWidth + 1,
                panelTop + panelHeight + 1, BORDER);
        graphics.fill(panelLeft, panelTop, panelLeft + panelWidth,
                panelTop + panelHeight, PANEL);
        graphics.centeredText(font, "POISN CALCULATOR", width / 2, panelTop + 17, TEXT);
        graphics.centeredText(font, result.isEmpty()
                ? Component.translatable("screen.poisnmod.calculator_hint")
                : Component.literal(result), width / 2, panelTop + 31, MUTED);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (super.keyPressed(event)) return true;
        if (event.key() == 257 || event.key() == 335) {\n            calculate();\n            return true;\n        }\n        if (event.key() == 256) {
            onClose();
            return true;
        }
        return false;
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(returnScreen != null ? returnScreen : new PoisnScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class ExpressionParser {
        private final String source;
        private int position;

        private ExpressionParser(String source) {
            this.source = source.replace("×", "*").replace("÷", "/").replace("−", "-")
                    .replace(" ", "");
        }

        private double parse() {
            double value = expression();
            if (position != source.length()) throw new IllegalArgumentException();
            return value;
        }

        private double expression() {
            double value = term();
            while (take('+') || take('-')) {
                char operator = source.charAt(position - 1);
                double right = term();
                value = operator == '+' ? value + right : value - right;
            }
            return value;
        }

        private double term() {
            double value = factor();
            while (true) {
                if (take('*')) value *= factor();
                else if (take('/')) value /= factor();
                else return value;
            }
        }

        private double factor() {
            if (take('+')) return factor();
            if (take('-')) return -factor();
            if (take('(')) {
                double value = expression();
                if (!take(')')) throw new IllegalArgumentException();
                return value;
            }
            int start = position;
            boolean decimal = false;
            while (position < source.length()) {
                char c = source.charAt(position);
                if (Character.isDigit(c)) position++;
                else if (c == '.' && !decimal) {
                    decimal = true;
                    position++;
                } else break;
            }
            if (start == position) throw new IllegalArgumentException();
            double value = Double.parseDouble(source.substring(start, position));
            if (position < source.length()) {
                char suffix = Character.toLowerCase(source.charAt(position));
                if (suffix == 'k' || suffix == 'm') {
                    position++;
                    value *= suffix == 'k' ? 1_000.0 : 1_000_000.0;
                }
            }
            return value;
        }

        private boolean take(char expected) {
            if (position < source.length() && source.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }
    }
}
