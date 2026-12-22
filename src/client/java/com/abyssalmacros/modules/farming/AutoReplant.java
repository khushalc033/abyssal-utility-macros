package com.abyssalmacros.modules.farming;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.IntSetting;
import com.abyssalmacros.setting.ItemListSetting;
import com.abyssalmacros.util.Inv;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class AutoReplant extends Module {
	private static final Map<Block, Item> SEEDS = Map.of(
		Blocks.WHEAT, Items.WHEAT_SEEDS,
		Blocks.CARROTS, Items.CARROT,
		Blocks.POTATOES, Items.POTATO,
		Blocks.BEETROOTS, Items.BEETROOT_SEEDS,
		Blocks.NETHER_WART, Items.NETHER_WART
	);
	private static final List<String> CROP_OPTIONS = List.of(
		"minecraft:wheat_seeds",
		"minecraft:carrot",
		"minecraft:potato",
		"minecraft:beetroot_seeds",
		"minecraft:nether_wart"
	);

	private final ItemListSetting supportedCrops = new ItemListSetting("Supported Crops", CROP_OPTIONS, Set.copyOf(CROP_OPTIONS));
	private final IntSetting replantDelay = new IntSetting("Replant Delay", 0, 0, 40);
	private final BoolSetting autoSwitchSeeds = new BoolSetting("Auto-Switch Seeds", true);
	private final BoolSetting onlyMatureCrops = new BoolSetting("Only Mature Crops", true);
	private final Deque<Replant> queue = new ArrayDeque<>();

	private record Replant(BlockPos pos, Item seed, Block soil, long dueTick) {
	}

	public AutoReplant() {
		super("Auto-Replant", "Replants the seed on farmland after you break a crop you are looking at.", Category.FARMING);
		register(supportedCrops, replantDelay, autoSwitchSeeds, onlyMatureCrops);
	}

	@Override
	protected void onDisable() {
		queue.clear();
	}

	public void onBlockBroken(BlockPos pos, BlockState state) {
		Item seed = SEEDS.get(state.getBlock());
		if (!isEnabled() || seed == null || !supportedCrops.contains(BuiltInRegistries.ITEM.getKey(seed).toString())) return;
		if (onlyMatureCrops.get() && !mature(state)) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		Block soil = state.is(Blocks.NETHER_WART) ? Blocks.SOUL_SAND : Blocks.FARMLAND;
		queue.add(new Replant(pos.immutable(), seed, soil, mc.player.tickCount + replantDelay.get()));
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null || mc.level == null || mc.gameMode == null) {
			queue.clear();
			return;
		}
		if (mc.gui.screen() != null || player.isUsingItem()) return;
		Replant next = queue.peek();
		if (next == null || player.tickCount < next.dueTick()) return;
		queue.poll();
		plant(mc, player, next);
	}

	private void plant(Minecraft mc, LocalPlayer player, Replant task) {
		BlockPos pos = task.pos();
		if (!player.isWithinBlockInteractionRange(pos.below(), 0) || !mc.level.getBlockState(pos).isAir() || !mc.level.getBlockState(pos.below()).is(task.soil())) return;
		Inventory inventory = player.getInventory();
		int original = inventory.getSelectedSlot();
		InteractionHand hand = null;
		if (player.getMainHandItem().is(task.seed())) {
			hand = InteractionHand.MAIN_HAND;
		} else if (player.getOffhandItem().is(task.seed())) {
			hand = InteractionHand.OFF_HAND;
		} else if (autoSwitchSeeds.get()) {
			for (int slot = 0; slot < Inv.HOTBAR_SIZE && hand == null; slot++) {
				if (inventory.getItem(slot).is(task.seed())) {
					inventory.setSelectedSlot(slot);
					hand = InteractionHand.MAIN_HAND;
				}
			}
		}
		if (hand == null) return;
		try {
			mc.gameMode.useItemOn(player, hand, new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false));
		} finally {
			if (inventory.getSelectedSlot() != original) inventory.setSelectedSlot(original);
		}
	}

	private static boolean mature(BlockState state) {
		if (state.getBlock() instanceof CropBlock crop) return crop.isMaxAge(state);
		return state.getValue(NetherWartBlock.AGE) >= NetherWartBlock.MAX_AGE;
	}
}
