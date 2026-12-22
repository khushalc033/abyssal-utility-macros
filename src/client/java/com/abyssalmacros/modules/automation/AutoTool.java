package com.abyssalmacros.modules.automation;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.EnumSetting;
import com.abyssalmacros.setting.IntSetting;
import com.abyssalmacros.util.Inv;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class AutoTool extends Module {
	private static final float CORRECT_TOOL_BONUS = 100.0F;
	private static final float ENCHANT_BONUS = 0.5F;

	public enum EnchantPriority {
		NONE,
		FORTUNE,
		SILK_TOUCH
	}

	private final BoolSetting switchBack = new BoolSetting("Switch Back", true);
	private final BoolSetting durabilityGuard = new BoolSetting("Durability Guard", true);
	private final IntSetting minDurability = new IntSetting("Min Durability", 10, 1, 500);
	private final EnumSetting<EnchantPriority> enchantPriority = new EnumSetting<>("Enchantment Priority", EnchantPriority.NONE);
	private int savedSlot = -1;

	public AutoTool() {
		super("Auto-Tool", "Switches to the best hotbar tool while you mine and never picks a tool below the durability floor.", Category.AUTOMATION);
		minDurability.visibleWhen(durabilityGuard::get);
		register(switchBack, durabilityGuard, minDurability, enchantPriority);
	}

	@Override
	protected void onDisable() {
		restore(Minecraft.getInstance().player);
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || mc.gameMode == null) return;
		BlockState state = mc.hitResult instanceof BlockHitResult hit ? mc.level.getBlockState(hit.getBlockPos()) : null;
		if (state == null || state.isAir() || !(mc.gameMode.isDestroying() || mc.options.keyAttack.isDown())) {
			restore(player);
			return;
		}
		int best = bestSlot(player, state);
		Inventory inventory = player.getInventory();
		if (best < 0 || best == inventory.getSelectedSlot()) return;
		if (savedSlot < 0) savedSlot = inventory.getSelectedSlot();
		inventory.setSelectedSlot(best);
	}

	private void restore(LocalPlayer player) {
		if (savedSlot < 0 || player == null) return;
		if (switchBack.get()) player.getInventory().setSelectedSlot(savedSlot);
		savedSlot = -1;
	}

	private int bestSlot(LocalPlayer player, BlockState state) {
		Inventory inventory = player.getInventory();
		int current = inventory.getSelectedSlot();
		int best = -1;
		float bestScore = 0;
		for (int slot = 0; slot < Inv.HOTBAR_SIZE; slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.isEmpty() || (durabilityGuard.get() && lowDurability(stack))) continue;
			float score = score(stack, state);
			if (best < 0 || score > bestScore || (score == bestScore && slot == current)) {
				best = slot;
				bestScore = score;
			}
		}
		return best;
	}

	private float score(ItemStack stack, BlockState state) {
		float score = stack.getDestroySpeed(state);
		if (stack.isCorrectToolForDrops(state)) score += CORRECT_TOOL_BONUS;
		return switch (enchantPriority.get()) {
			case NONE -> score;
			case FORTUNE -> hasEnchantment(stack, Enchantments.FORTUNE) ? score + ENCHANT_BONUS : score;
			case SILK_TOUCH -> hasEnchantment(stack, Enchantments.SILK_TOUCH) ? score + ENCHANT_BONUS : score;
		};
	}

	private boolean lowDurability(ItemStack stack) {
		return stack.isDamageableItem() && stack.getMaxDamage() - stack.getDamageValue() <= minDurability.get();
	}

	private static boolean hasEnchantment(ItemStack stack, ResourceKey<Enchantment> enchantment) {
		return stack.getEnchantments().keySet().stream().anyMatch(holder -> holder.is(enchantment));
	}
}
