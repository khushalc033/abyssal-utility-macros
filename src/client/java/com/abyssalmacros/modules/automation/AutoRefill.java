package com.abyssalmacros.modules.automation;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.IntSetting;
import com.abyssalmacros.util.Inv;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

public final class AutoRefill extends Module {
	private final IntSetting refillThreshold = new IntSetting("Refill Threshold", 8, 1, 63);
	private final IntSetting refillDelay = new IntSetting("Refill Delay", 1, 0, 40);
	private final BoolSetting refillOffhand = new BoolSetting("Refill Offhand", true);
	private final BoolSetting matchComponents = new BoolSetting("Match Data Components", true);
	private int cooldown;

	public AutoRefill() {
		super("Auto-Refill", "Tops up low hotbar and offhand stacks from matching items in your main inventory.", Category.AUTOMATION);
		register(refillThreshold, refillDelay, refillOffhand, matchComponents);
	}

	@Override
	protected void onDisable() {
		cooldown = 0;
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.gameMode == null || player.containerMenu != player.inventoryMenu
			|| !player.inventoryMenu.getCarried().isEmpty() || player.isSpectator() || !player.isAlive()) return;
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		boolean moved = false;
		for (int slot = 0; slot < Inv.HOTBAR_SIZE && !moved; slot++) moved = refill(mc, player, slot);
		if (!moved && refillOffhand.get()) moved = refill(mc, player, Inventory.SLOT_OFFHAND);
		if (moved) cooldown = refillDelay.get();
	}

	private boolean refill(Minecraft mc, LocalPlayer player, int targetSlot) {
		Inventory inventory = player.getInventory();
		ItemStack target = inventory.getItem(targetSlot);
		if (target.isEmpty() || !target.isStackable() || target.getCount() > refillThreshold.get()) return false;
		if (target.getCount() >= target.getMaxStackSize()) return false;
		int best = -1;
		int fallback = -1;
		for (int source = Inv.HOTBAR_SIZE; source < Inventory.INVENTORY_SIZE; source++) {
			ItemStack candidate = inventory.getItem(source);
			if (!ItemStack.isSameItem(candidate, target)) continue;
			if (ItemStack.isSameItemSameComponents(candidate, target)) {
				if (best < 0 || candidate.getCount() > inventory.getItem(best).getCount()) best = source;
			} else if (!matchComponents.get() && candidate.getCount() > target.getCount()) {
				fallback = source;
			}
		}
		if (best < 0) best = fallback;
		if (best < 0) return false;
		int source = Inv.menuSlot(player, best);
		int destination = Inv.menuSlot(player, targetSlot);
		if (source < 0 || destination < 0) return false;
		int before = target.getCount();
		// Swap full stacks directly. Merge smaller compatible stacks without losing the remainder.
		if (ItemStack.isSameItemSameComponents(inventory.getItem(best), target)
			&& inventory.getItem(best).getCount() < target.getMaxStackSize()) {
			Inv.moveStack(mc, player, source, destination);
		} else {
			mc.gameMode.handleContainerInput(player.inventoryMenu.containerId, source, targetSlot, ContainerInput.SWAP, player);
		}
		return inventory.getItem(targetSlot).getCount() > before;
	}
}
