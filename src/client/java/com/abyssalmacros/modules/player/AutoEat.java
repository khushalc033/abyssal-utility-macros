package com.abyssalmacros.modules.player;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.IntSetting;
import com.abyssalmacros.util.Inv;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.consume_effects.TeleportRandomlyConsumeEffect;

public final class AutoEat extends Module {
	private static final int MAX_EAT_TICKS = 80;

	private final IntSetting hungerThreshold = new IntSetting("Hunger Threshold", 16, 0, 20);
	private final BoolSetting eatOnLowHealth = new BoolSetting("Eat On Low Health", true);
	private final IntSetting healthThreshold = new IntSetting("Health Threshold", 10, 1, 20);
	private final BoolSetting preferOffhand = new BoolSetting("Prefer Offhand", true);
	private final BoolSetting avoidHarmfulFood = new BoolSetting("Avoid Harmful Food", true);

	private boolean eating;
	private int eatTicks;
	private int previousSlot = -1;
	private int foodSlot = -1;

	private record Choice(InteractionHand hand, int slot) {
	}

	public AutoEat() {
		super("Auto-Eat", "Eats the best valid food when hunger or health drops, pausing clicks and restoring your slot.", Category.PLAYER);
		healthThreshold.visibleWhen(eatOnLowHealth::get);
		register(hungerThreshold, eatOnLowHealth, healthThreshold, preferOffhand, avoidHarmfulFood);
	}

	public boolean isEating() {
		return eating;
	}

	@Override
	protected void onDisable() {
		finish(Minecraft.getInstance());
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.gameMode == null) return;
		if (eating) {
			continueEating(mc, player);
			return;
		}
		if (mc.gui.screen() != null || player.isCreative() || player.isUsingItem() || !needsFood(player)) return;
		Choice choice = bestFood(player);
		if (choice != null) startEating(mc, player, choice);
	}

	private boolean needsFood(LocalPlayer player) {
		return player.getFoodData().getFoodLevel() <= hungerThreshold.get()
			|| (eatOnLowHealth.get() && player.getHealth() <= healthThreshold.get());
	}

	private Choice bestFood(LocalPlayer player) {
		int deficit = 20 - player.getFoodData().getFoodLevel();
		Choice best = null;
		int bestDistance = Integer.MAX_VALUE;
		for (Choice option : options()) {
			ItemStack stack = stackAt(player, option);
			FoodProperties food = stack.get(DataComponents.FOOD);
			if (food == null || !player.canEat(food.canAlwaysEat()) || (avoidHarmfulFood.get() && harmful(stack))) continue;
			int distance = Math.abs(food.nutrition() - deficit);
			if (distance < bestDistance) {
				best = option;
				bestDistance = distance;
			}
		}
		return best;
	}

	private List<Choice> options() {
		List<Choice> options = new ArrayList<>();
		for (int slot = 0; slot < Inv.HOTBAR_SIZE; slot++) options.add(new Choice(InteractionHand.MAIN_HAND, slot));
		options.add(new Choice(InteractionHand.OFF_HAND, -1));
		if (preferOffhand.get()) Collections.rotate(options, 1);
		return options;
	}

	private static ItemStack stackAt(LocalPlayer player, Choice choice) {
		return choice.hand() == InteractionHand.OFF_HAND ? player.getOffhandItem() : player.getInventory().getItem(choice.slot());
	}

	private static boolean harmful(ItemStack stack) {
		Consumable consumable = stack.get(DataComponents.CONSUMABLE);
		if (consumable == null) return false;
		for (ConsumeEffect effect : consumable.onConsumeEffects()) {
			if (effect instanceof TeleportRandomlyConsumeEffect) return true;
			if (effect instanceof ApplyStatusEffectsConsumeEffect status && status.effects().stream().anyMatch(instance -> instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)) {
				return true;
			}
		}
		return false;
	}

	private void startEating(Minecraft mc, LocalPlayer player, Choice choice) {
		Inventory inventory = player.getInventory();
		if (choice.hand() == InteractionHand.MAIN_HAND && choice.slot() != inventory.getSelectedSlot()) {
			previousSlot = inventory.getSelectedSlot();
			foodSlot = choice.slot();
			inventory.setSelectedSlot(choice.slot());
		}
		mc.gameMode.useItem(player, choice.hand());
		eating = true;
		eatTicks = 0;
		mc.options.keyUse.setDown(true);
	}

	private void continueEating(Minecraft mc, LocalPlayer player) {
		eatTicks++;
		if (player.isUsingItem() && eatTicks < MAX_EAT_TICKS) {
			mc.options.keyUse.setDown(true);
			return;
		}
		finish(mc);
	}

	private void finish(Minecraft mc) {
		if (!eating) return;
		eating = false;
		mc.options.keyUse.setDown(false);
		LocalPlayer player = mc.player;
		if (player != null && previousSlot >= 0 && player.getInventory().getSelectedSlot() == foodSlot) {
			player.getInventory().setSelectedSlot(previousSlot);
		}
		previousSlot = -1;
		foodSlot = -1;
	}
}
