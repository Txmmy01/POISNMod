package de.poisn;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

public final class PoisnSellMacro {
    private enum State {
        IDLE, WAITING_FOR_GUI, TRANSFERRING, WAITING_FOR_CLOSE
    }

    private static State state = State.IDLE;
    private static int delay;
    private static int playerSlot;

    private PoisnSellMacro() {
    }

    public static boolean isRunning() {
        return state != State.IDLE;
    }

    public static void start(Minecraft client) {
        if (client.player == null || isRunning()) return;
        playerSlot = 0;
        delay = 0;
        state = State.WAITING_FOR_GUI;
        client.player.connection.sendCommand("sell");
    }

    public static void stop() {
        state = State.IDLE;
        delay = 0;
    }

    public static void tick(Minecraft client) {
        if (!isRunning()) return;
        if (client.player == null || client.gameMode == null) {
            stop();
            return;
        }

        if (delay > 0) {
            delay--;
            return;
        }

        switch (state) {
            case WAITING_FOR_GUI -> {
                if (client.gui.screen() instanceof AbstractContainerScreen<?>) {
                    state = State.TRANSFERRING;
                    playerSlot = 0;
                }
            }
            case TRANSFERRING -> transferNextSlot(client);
            case WAITING_FOR_CLOSE -> {
                if (client.gui.screen() == null) {
                    delay = 8;
                    client.player.connection.sendCommand("sell");
                    state = State.WAITING_FOR_GUI;
                }
            }
            case IDLE -> {
            }
        }
    }

    private static void transferNextSlot(Minecraft client) {
        if (!(client.gui.screen() instanceof AbstractContainerScreen<?>)) {
            state = State.WAITING_FOR_CLOSE;
            return;
        }

        var player = client.player;
        var menu = player.containerMenu;
        var inventory = player.getInventory();

        while (playerSlot < menu.slots.size()) {
            Slot slot = menu.slots.get(playerSlot++);
            if (slot.container == inventory && slot.hasItem()) {
                client.gameMode.handleContainerInput(
                        menu.containerId, slot.index, 0, ContainerInput.QUICK_MOVE, player
                );
                delay = 2;
                return;
            }
        }

        state = State.WAITING_FOR_CLOSE;
        client.gui.setScreen(null);
    }
}
