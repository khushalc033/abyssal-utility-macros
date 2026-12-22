package com.abyssalmacros.modules.automation;

import com.abyssalmacros.Modules;
import com.abyssalmacros.mixin.MinecraftAccessor;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.modules.farming.AutoMobKiller;
import com.abyssalmacros.modules.player.AutoEat;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.EnumSetting;
import com.abyssalmacros.setting.IntSetting;
import com.abyssalmacros.setting.KeybindSetting;
import com.abyssalmacros.util.Keys;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.phys.HitResult;

public final class AutoClicker extends Module {
	private static final double TICKS_PER_SECOND = 20.0;
	private static final double MAX_PENDING_CLICKS = 1.0;

	public enum ClickButton {
		LEFT,
		RIGHT
	}

	public enum ClickMode {
		HOLD,
		TIMED
	}

	private final EnumSetting<ClickButton> button = new EnumSetting<>("Button", ClickButton.LEFT);
	private final EnumSetting<ClickMode> mode = new EnumSetting<>("Mode", ClickMode.TIMED);
	private final IntSetting minCps = new IntSetting("Min CPS", 8, 1, 40);
	private final IntSetting maxCps = new IntSetting("Max CPS", 12, 1, 40);
	private final BoolSetting cooldownSync = new BoolSetting("Cooldown Sync", false);
	private final BoolSetting pauseOnGui = new BoolSetting("Pause On GUI Open", true);
	private final KeybindSetting pauseKey = new KeybindSetting("Pause Key", Keys.NONE);
	private double pendingClicks;
	private KeyMapping heldKey;

	public AutoClicker() {
		super("Auto-Clicker", "Hold or repeat clicks. Automated left clicks only hit blocks.", Category.AUTOMATION);
		minCps.visibleWhen(() -> mode.get() == ClickMode.TIMED);
		maxCps.visibleWhen(() -> mode.get() == ClickMode.TIMED);
		register(button, mode, minCps, maxCps, cooldownSync, pauseOnGui, pauseKey);
	}

	@Override
	protected void onDisable() {
		pause();
	}

	public void pause() {
		release();
		pendingClicks = 0;
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.gameMode == null || paused(mc)
			|| (button.get() == ClickButton.LEFT && (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.BLOCK
				|| player.getMainHandItem().has(DataComponents.PIERCING_WEAPON)))) {
			pause();
			return;
		}
		KeyMapping key = button.get() == ClickButton.LEFT ? mc.options.keyAttack : mc.options.keyUse;
		if (heldKey != null && (mode.get() != ClickMode.HOLD || heldKey != key)) release();
		if (mode.get() == ClickMode.HOLD) {
			hold(key);
			return;
		}
		pendingClicks = Math.min(pendingClicks + randomCps() / TICKS_PER_SECOND, MAX_PENDING_CLICKS);
		if (pendingClicks < MAX_PENDING_CLICKS || !ready(mc, player)) return;
		pendingClicks -= MAX_PENDING_CLICKS;
		if (button.get() == ClickButton.LEFT) {
			((MinecraftAccessor) mc).abyssalmacros$startAttack();
		} else {
			((MinecraftAccessor) mc).abyssalmacros$startUseItem();
		}
	}

	private void hold(KeyMapping key) {
		if (key.isDown()) return;
		key.setDown(true);
		heldKey = key;
	}

	private void release() {
		if (heldKey == null) return;
		heldKey.setDown(false);
		heldKey = null;
	}

	private boolean paused(Minecraft mc) {
		if (pauseOnGui.get() && mc.gui.screen() != null) return true;
		if (pauseKey.get() != Keys.NONE && InputConstants.isKeyDown(mc.getWindow(), pauseKey.get())) return true;
		return Modules.get(AutoEat.class).isEating() || Modules.get(AutoMobKiller.class).isEnabled();
	}

	private boolean ready(Minecraft mc, LocalPlayer player) {
		if (!cooldownSync.get()) return true;
		if (button.get() == ClickButton.RIGHT) return ((MinecraftAccessor) mc).abyssalmacros$getRightClickDelay() == 0;
		return player.getAttackStrengthScale(0.0F) >= 1.0F;
	}

	private int randomCps() {
		int low = minCps.get();
		return ThreadLocalRandom.current().nextInt(low, Math.max(low, maxCps.get()) + 1);
	}
}
