package com.abyssalmacros.command;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class Chat {
	private static final Component PREFIX = Component.literal("[Abyssal] ").withStyle(ChatFormatting.AQUA);

	private Chat() {
	}

	public static Component info(String text) {
		return Component.empty().append(PREFIX).append(Component.literal(text).withStyle(ChatFormatting.WHITE));
	}

	public static Component error(String text) {
		return Component.empty().append(PREFIX).append(Component.literal(text).withStyle(ChatFormatting.RED));
	}

	public static void local(Component message) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) mc.player.sendSystemMessage(message);
	}
}
