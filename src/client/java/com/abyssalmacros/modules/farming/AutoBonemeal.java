package com.abyssalmacros.modules.farming;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.EnumSetting;
import com.abyssalmacros.setting.IntSetting;
import com.abyssalmacros.util.Inv;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class AutoBonemeal extends Module {
	public enum TargetMode {
		CROPS_ONLY,
		SAPLINGS_ONLY,
		ALL_BONEMEALABLE
	}

	private final IntSetting clickDelay = new IntSetting("Click Delay", 2, 0, 40);
	private final EnumSetting<TargetMode> targetMode = new EnumSetting<>("Target Mode", TargetMode.CROPS_ONLY);
	private final BoolSetting autoSwitchBonemeal = new BoolSetting("Auto-Switch Bonemeal", true);
	private int cooldown;

	public AutoBonemeal() {
		super("Auto-Bonemeal", "Right-clicks bonemeal onto the crop or sapling you look at until it is mature.", Category.FARMING);
		register(clickDelay, targetMode, autoSwitchBonemeal);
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
		if (!(mc.hitResult instanceof BlockHitResult hit)) return;
		BlockPos pos = hit.getBlockPos();
		BlockState state = mc.level.getBlockState(pos);
		if (!(state.getBlock() instanceof BonemealableBlock growable) || !matchesMode(state) || !growable.isValidBonemealTarget(mc.level, pos, state)) return;
		InteractionHand hand = bonemealHand(player);
		if (hand == null) return;
		mc.gameMode.useItemOn(player, hand, hit);
		cooldown = clickDelay.get();
	}

	private boolean matchesMode(BlockState state) {
		return switch (targetMode.get()) {
			case CROPS_ONLY -> state.getBlock() instanceof CropBlock;
			case SAPLINGS_ONLY -> state.getBlock() instanceof SaplingBlock;
			case ALL_BONEMEALABLE -> true;
		};
	}

	private InteractionHand bonemealHand(LocalPlayer player) {
		if (player.getMainHandItem().is(Items.BONE_MEAL)) return InteractionHand.MAIN_HAND;
		if (autoSwitchBonemeal.get()) {
			for (int slot = 0; slot < Inv.HOTBAR_SIZE; slot++) {
				if (player.getInventory().getItem(slot).is(Items.BONE_MEAL)) {
					player.getInventory().setSelectedSlot(slot);
					return InteractionHand.MAIN_HAND;
				}
			}
		}
		return player.getOffhandItem().is(Items.BONE_MEAL) ? InteractionHand.OFF_HAND : null;
	}
}
