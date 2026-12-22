package com.abyssalmacros.modules.player;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class Sprint extends Module {
	private static final int SPRINT_FOOD_LEVEL = 6;

	private final BoolSetting omnidirectional = new BoolSetting("Omnidirectional", false);
	private final BoolSetting keepSprintWhileEating = new BoolSetting("Keep Sprint While Eating", true);

	public Sprint() {
		super("Sprint", "Sprints automatically while moving forward when vanilla sprint conditions allow.", Category.PLAYER);
		register(omnidirectional, keepSprintWhileEating);
	}

	public boolean omnidirectionalMovement(LocalPlayer player) {
		return isEnabled() && omnidirectional.get() && player.input.getMoveVector().lengthSquared() > 0;
	}

	public boolean keepsSprintWhileEating() {
		return isEnabled() && keepSprintWhileEating.get();
	}

	@Override
	public void onTick() {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || player.isSprinting() || !canStart(player)) return;
		boolean moving = omnidirectional.get() ? player.input.getMoveVector().lengthSquared() > 0 : player.input.hasForwardImpulse();
		if (moving) player.setSprinting(true);
	}

	private boolean canStart(LocalPlayer player) {
		boolean hasFood = player.getFoodData().getFoodLevel() > SPRINT_FOOD_LEVEL || player.getAbilities().mayfly;
		boolean eatingBlocks = player.isUsingItem() && !keepsSprintWhileEating();
		return hasFood && !eatingBlocks && !player.isShiftKeyDown() && !player.isPassenger() && !player.isFallFlying()
			&& !player.isSwimming() && !player.horizontalCollision;
	}
}
