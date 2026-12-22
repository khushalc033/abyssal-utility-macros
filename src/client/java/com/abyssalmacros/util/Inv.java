package com.abyssalmacros.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

public final class Inv {
	public static final int HOTBAR_SIZE = 9;

	private Inv() {
	}

	public static int menuSlot(LocalPlayer player, int inventorySlot) {
		Inventory inventory = player.getInventory();
		for (Slot slot : player.inventoryMenu.slots) {
			if (slot.container == inventory && slot.getContainerSlot() == inventorySlot) return slot.index;
		}
		return -1;
	}

	public static void moveStack(Minecraft mc, LocalPlayer player, int fromMenuSlot, int toMenuSlot) {
		int windowId = player.inventoryMenu.containerId;
		mc.gameMode.handleContainerInput(windowId, fromMenuSlot, 0, ContainerInput.PICKUP, player);
		mc.gameMode.handleContainerInput(windowId, toMenuSlot, 0, ContainerInput.PICKUP, player);
		if (!player.inventoryMenu.getCarried().isEmpty()) {
			mc.gameMode.handleContainerInput(windowId, fromMenuSlot, 0, ContainerInput.PICKUP, player);
		}
	}
}
