package com.abyssalmacros.modules.visual;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public final class BetterTab extends Module {
	private final BoolSetting colour = new BoolSetting("Colour Ping", true);

	public BetterTab() {
		super("Better TAB", "Adds server-reported latency in milliseconds next to each player.", Category.VISUALS);
		register(colour);
	}

	public Component withPing(Component name, int latency) {
		ChatFormatting tint = !colour.get() || latency < 0 ? ChatFormatting.GRAY
			: latency < 100 ? ChatFormatting.GREEN : latency < 200 ? ChatFormatting.YELLOW : ChatFormatting.RED;
		return Component.empty().append(name).append(Component.literal(latency < 0 ? " --" : " " + latency + "ms").withStyle(tint));
	}
}
