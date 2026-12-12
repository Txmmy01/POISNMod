package de.poisn;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import java.util.Locale;

public final class PoisnSellMacro {
    private enum State { IDLE, WAITING_FOR_GUI, TRANSFERRING, WAITING_FOR_TRANSFER }
    private static final int GUI_TIMEOUT_TICKS = 100;
    private static final int TRANSFER_TIMEOUT_TICKS = 20;
    private static final int MAX_TRANSFER_ATTEMPTS = 2;
    private static State state = State.IDLE;
    private static int delay, waitTicks, playerSlot, transferAttempts, pendingSlotIndex = -1, pendingCount;
    private static ItemStack pendingStack = ItemStack.EMPTY;

    private PoisnSellMacro() {}
    public static boolean isRunning() { return state != State.IDLE; }
    public static void start(Minecraft client) {
        if (client.player == null || isRunning()) return;
        reset();
        state = State.WAITING_FOR_GUI;
        client.player.connection.sendCommand("sell");
    }
    public static void stop() { reset(); }
    private static void reset() {
        state = State.IDLE; delay = 0; waitTicks = 0; playerSlot = 0;
        transferAttempts = 0; pendingSlotIndex = -1; pendingCount = 0;
        pendingStack = ItemStack.EMPTY;
    }

    public static void tick(Minecraft client) {
        if (!isRunning()) return;
        if (client.player == null || client.gameMode == null) { stop(); return; }
        if (delay > 0) { delay--; return; }
        switch (state) {
            case WAITING_FOR_GUI -> {
                if (client.gui.screen() != null) {
                    if (client.gui.screen() instanceof AbstractContainerScreen<?> screen
                            && isRecognizedSellScreen(screen) && hasExpectedPlayerInventory(client)) {
                        state = State.TRANSFERRING; playerSlot = 0; waitTicks = 0;
                    } else stop();
                } else if (++waitTicks > GUI_TIMEOUT_TICKS) stop();
            }
            case TRANSFERRING -> transferNextSlot(client);
            case WAITING_FOR_TRANSFER -> verifyTransfer(client);
            case IDLE -> {}
        }
    }

    private static boolean isRecognizedSellScreen(AbstractContainerScreen<?> screen) {
        String title = screen.getTitle().getString().strip().toLowerCase(Locale.ROOT);
        return title.equals("sell") || title.equals("verkaufen")
                || title.equals("sell items") || title.equals("items verkaufen");
    }
    private static boolean hasExpectedPlayerInventory(Minecraft client) {
        if (client.player == null || client.player.containerMenu == null) return false;
        int count = 0;
        for (Slot slot : client.player.containerMenu.slots)
            if (slot.container == client.player.getInventory()) count++;
        return count == 36;
    }
    private static boolean isSafeToSell(ItemStack stack, int inventoryIndex) {
        if (stack.isEmpty() || inventoryIndex >= 27) return false;
        if (stack.isEnchanted() || stack.getMaxDamage() > 0) return false;
        return !(stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof ShulkerBoxBlock);
    }
    private static void transferNextSlot(Minecraft client) {
        if (!(client.gui.screen() instanceof AbstractContainerScreen<?> screen)
                || !isRecognizedSellScreen(screen) || !hasExpectedPlayerInventory(client)) {
            stop(); return;
        }
        var player = client.player;
        var menu = player.containerMenu;
        var inventory = player.getInventory();
        while (playerSlot < menu.slots.size()) {
            Slot slot = menu.slots.get(playerSlot++);
            if (slot.container != inventory || !slot.hasItem()
                    || !isSafeToSell(slot.getItem(), slot.index)) continue;
            pendingSlotIndex = slot.index;
            pendingStack = slot.getItem().copy();
            pendingCount = pendingStack.getCount();
            transferAttempts = 1;
            client.gameMode.handleContainerInput(menu.containerId, slot.index, 0,
                    ContainerInput.QUICK_MOVE, player);
            waitTicks = 0; state = State.WAITING_FOR_TRANSFER; delay = 2;
            return;
        }
        client.gui.setScreen(null);
        stop();
    }
    private static void verifyTransfer(Minecraft client) {
        if (!(client.gui.screen() instanceof AbstractContainerScreen<?> screen)
                || !isRecognizedSellScreen(screen) || !hasExpectedPlayerInventory(client)) {
            stop(); return;
        }
        Slot slot = null;
        for (Slot candidate : client.player.containerMenu.slots) {
            if (candidate.container == client.player.getInventory()
                    && candidate.index == pendingSlotIndex) { slot = candidate; break; }
        }
        boolean moved = slot == null || !slot.hasItem()
                || !ItemStack.isSameItemSameComponents(slot.getItem(), pendingStack)
                || slot.getItem().getCount() < pendingCount;
        if (moved) {
            pendingSlotIndex = -1; pendingStack = ItemStack.EMPTY; pendingCount = 0;
            state = State.TRANSFERRING; delay = 2; return;
        }
        if (++waitTicks < TRANSFER_TIMEOUT_TICKS) return;
        if (transferAttempts >= MAX_TRANSFER_ATTEMPTS) { stop(); return; }
        transferAttempts++; waitTicks = 0;
        client.gameMode.handleContainerInput(client.player.containerMenu.containerId,
                slot.index, 0, ContainerInput.QUICK_MOVE, client.player);
    }
}
