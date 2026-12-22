package com.abyssalmacros.modules.farming;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.DoubleSetting;
import com.abyssalmacros.setting.IntSetting;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

public final class AutoBreed extends Module {
	private final IntSetting interactDelay = new IntSetting("Interact Delay", 3, 0, 40);
	private final DoubleSetting maxRange = new DoubleSetting("Max Range", 3.0, 1.0, 6.0, 0.1);
	private final BoolSetting requireCrosshair = new BoolSetting("Require Crosshair", false);
	private int cooldown;

	public AutoBreed() {
		super("Auto-Breed", "Feeds breedable animals in reach while you hold their breeding food.", Category.FARMING);
		register(interactDelay, maxRange, requireCrosshair);
	}

	@Override
	protected void onDisable() {
		cooldown = 0;
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || mc.gameMode == null || mc.gui.screen() != null) return;
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		for (InteractionHand hand : InteractionHand.values()) {
			ItemStack food = player.getItemInHand(hand);
			if (food.isEmpty()) continue;
			Optional<Animal> target = findTarget(mc, player, food);
			if (target.isEmpty()) continue;
			mc.gameMode.interact(player, target.get(), new EntityHitResult(target.get()), hand);
			cooldown = interactDelay.get();
			return;
		}
	}

	private Optional<Animal> findTarget(Minecraft mc, LocalPlayer player, ItemStack food) {
		double range = maxRange.get();
		if (requireCrosshair.get()) {
			return mc.hitResult instanceof EntityHitResult hit && hit.getEntity() instanceof Animal animal && canFeed(player, animal, food, range)
				? Optional.of(animal)
				: Optional.empty();
		}
		return mc.level.getEntitiesOfClass(Animal.class, player.getBoundingBox().inflate(range), animal -> canFeed(player, animal, food, range))
			.stream()
			.min(Comparator.comparingDouble(player::distanceToSqr));
	}

	private static boolean canFeed(LocalPlayer player, Animal animal, ItemStack food, double range) {
		return animal.isFood(food) && !animal.isBaby() && animal.canFallInLove() && player.distanceToSqr(animal) <= range * range;
	}
}
