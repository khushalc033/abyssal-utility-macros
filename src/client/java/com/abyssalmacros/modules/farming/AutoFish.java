package com.abyssalmacros.modules.farming;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.EnumSetting;
import com.abyssalmacros.setting.IntSetting;
import com.abyssalmacros.util.Inv;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AutoFish extends Module {
	private static final double BITE_DIP_VELOCITY = -0.2;
	private static final int SETTLE_TICKS = 20;
	private static final int SPLASH_WINDOW_TICKS = 10;
	private static final double SPLASH_RANGE = 1.5;
	private static final int HOOK_SPAWN_TICKS = 20;
	private static final int RETRIEVE_TIMEOUT_TICKS = 20;

	public enum DetectionMode {
		BOTH,
		BOBBER_MOTION,
		SPLASH_SOUND
	}

	private enum Phase {
		CAST,
		AWAIT_HOOK,
		WAIT_BITE,
		WAIT_REEL,
		RETRIEVING
	}

	private final EnumSetting<DetectionMode> detectionMode = new EnumSetting<>("Detection Mode", DetectionMode.BOTH);
	private final IntSetting reelDelay = new IntSetting("Reel Delay", 2, 0, 40);
	private final IntSetting recastDelay = new IntSetting("Recast Delay", 12, 0, 100);
	private final IntSetting humanJitter = new IntSetting("Human Jitter", 2, 0, 10);
	private final BoolSetting autoSwapRod = new BoolSetting("Auto-Swap Rod", true);
	private final IntSetting minRodDurability = new IntSetting("Min Rod Durability", 5, 1, 63);

	private Phase phase = Phase.CAST;
	private int timer;
	private int sinceCast;
	private int retrieveTicks;
	private int splashAge = Integer.MAX_VALUE;

	public AutoFish() {
		super("Auto-Fish", "Reels in when the bobber dips or the splash sound plays, then recasts.", Category.FARMING);
		minRodDurability.visibleWhen(autoSwapRod::get);
		register(detectionMode, reelDelay, recastDelay, humanJitter, autoSwapRod, minRodDurability);
	}

	@Override
	protected void onEnable() {
		reset();
	}

	@Override
	protected void onDisable() {
		reset();
	}

	private void reset() {
		phase = Phase.CAST;
		timer = 0;
		splashAge = Integer.MAX_VALUE;
	}

	public void onSplash(double x, double y, double z) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (isEnabled() && player != null && player.fishing != null && player.fishing.distanceToSqr(x, y, z) <= SPLASH_RANGE * SPLASH_RANGE) {
			splashAge = 0;
		}
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.gameMode == null || player.isUsingItem() || mc.gui.screen() != null) return;
		splashAge = splashAge == Integer.MAX_VALUE ? splashAge : splashAge + 1;
		InteractionHand hand = rodHand(player);
		if (hand == null) {
			reset();
			return;
		}
		FishingHook hook = player.fishing;
		if (hook == null) {
			noBobber(mc, player, hand);
		} else {
			bobberOut(mc, player, hand, hook);
		}
	}

	private void noBobber(Minecraft mc, LocalPlayer player, InteractionHand hand) {
		switch (phase) {
			case CAST -> {
				if (--timer <= 0) {
					mc.gameMode.useItem(player, hand);
					phase = Phase.AWAIT_HOOK;
					timer = HOOK_SPAWN_TICKS;
				}
			}
			case AWAIT_HOOK -> {
				if (--timer <= 0) {
					phase = Phase.CAST;
					timer = 0;
				}
			}
			default -> {
				phase = Phase.CAST;
				timer = recastDelay.get() + jitter();
			}
		}
	}

	private void bobberOut(Minecraft mc, LocalPlayer player, InteractionHand hand, FishingHook hook) {
		sinceCast++;
		switch (phase) {
			case CAST, AWAIT_HOOK -> {
				phase = Phase.WAIT_BITE;
				sinceCast = 0;
			}
			case WAIT_BITE -> {
				if (sinceCast > SETTLE_TICKS && bitten(hook)) {
					phase = Phase.WAIT_REEL;
					timer = Math.max(0, reelDelay.get() + jitter());
				}
			}
			case WAIT_REEL -> {
				if (--timer <= 0) {
					mc.gameMode.useItem(player, hand);
					phase = Phase.RETRIEVING;
					retrieveTicks = 0;
				}
			}
			case RETRIEVING -> {
				if (++retrieveTicks > RETRIEVE_TIMEOUT_TICKS) phase = Phase.WAIT_BITE;
			}
		}
	}

	private boolean bitten(FishingHook hook) {
		DetectionMode mode = detectionMode.get();
		boolean dip = mode != DetectionMode.SPLASH_SOUND && hook.isInWater() && hook.getDeltaMovement().y <= BITE_DIP_VELOCITY;
		boolean splash = mode != DetectionMode.BOBBER_MOTION && splashAge <= SPLASH_WINDOW_TICKS;
		if (splash) splashAge = Integer.MAX_VALUE;
		return dip || splash;
	}

	private InteractionHand rodHand(LocalPlayer player) {
		if (usable(player.getMainHandItem())) return InteractionHand.MAIN_HAND;
		if (autoSwapRod.get()) {
			for (int slot = 0; slot < Inv.HOTBAR_SIZE; slot++) {
				if (usable(player.getInventory().getItem(slot))) {
					player.getInventory().setSelectedSlot(slot);
					return InteractionHand.MAIN_HAND;
				}
			}
		}
		return usable(player.getOffhandItem()) ? InteractionHand.OFF_HAND : null;
	}

	private boolean usable(ItemStack stack) {
		if (!stack.is(Items.FISHING_ROD)) return false;
		return !autoSwapRod.get() || !stack.isDamageableItem() || stack.getMaxDamage() - stack.getDamageValue() > minRodDurability.get();
	}

	private int jitter() {
		int range = humanJitter.get();
		return range == 0 ? 0 : ThreadLocalRandom.current().nextInt(-range, range + 1);
	}
}
