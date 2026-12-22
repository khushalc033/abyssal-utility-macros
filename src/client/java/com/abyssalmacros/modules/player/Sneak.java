package com.abyssalmacros.modules.player;

import com.abyssalmacros.command.Chat;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class Sneak extends Module {
	private final BoolSetting persistInGuis = new BoolSetting("Persist In GUIs", true);
	private final BoolSetting disableOnFlyDismount = new BoolSetting("Disable On Fly / Dismount", true);

	public Sneak() {
		super("Sneak", "Locks crouch on until you toggle it off, keeping your nametag hidden while AFK.", Category.PLAYER);
		register(persistInGuis, disableOnFlyDismount);
	}

	@Override
	protected void onDisable() {
		Minecraft mc = Minecraft.getInstance();
		KeyMapping sneak = mc.options.keyShift;
		InputConstants.Key bound = KeyMappingHelper.getBoundKeyOf(sneak);
		boolean physicallyHeld = bound.getType() == InputConstants.Type.KEYSYM && InputConstants.isKeyDown(mc.getWindow(), bound.getValue());
		if (!physicallyHeld && sneak.isDown()) sneak.setDown(false);
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		if (player == null) return;
		if (disableOnFlyDismount.get() && (player.getAbilities().flying || player.isPassenger())) {
			setEnabled(false);
			Chat.local(Chat.info("Sneak disabled because you started flying or dismounted."));
			return;
		}
		if (mc.gui.screen() != null && !persistInGuis.get()) return;
		if (!mc.options.keyShift.isDown()) mc.options.keyShift.setDown(true);
	}
}
