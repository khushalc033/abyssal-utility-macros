package com.abyssalmacros;

import com.abyssalmacros.command.AbyssalCommands;
import com.abyssalmacros.command.Chat;
import com.abyssalmacros.command.Commands;
import com.abyssalmacros.config.ConfigManager;
import com.abyssalmacros.modules.safety.BetterChat;
import com.abyssalmacros.ui.ClickGuiScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AbyssalMacrosClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("Abyssal");
	private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("abyssalmacros", "main"));
	public static final KeyMapping OPEN_GUI = KeyMappingHelper.registerKeyMapping(
		new KeyMapping("key.abyssalmacros.open_gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY)
	);

	@Override
	public void onInitializeClient() {
		Modules.init();
		ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> {
			if (screen instanceof TitleScreen) ScreenEvents.afterExtract(screen).register((page, graphics, x, y, delta) ->
				graphics.text(mc.font, "Abyssal | Created by Devill_Lucifer", 4, page.height - 23, 0xFF71DAFF, true));
		});
		ConfigManager.init();
		ClientTickEvents.END_CLIENT_TICK.register(AbyssalMacrosClient::tick);
		ClientSendMessageEvents.ALLOW_CHAT.register(message -> {
			if (!Commands.isChatCommand(message)) return Modules.get(BetterChat.class).allowChat(message);
			Commands.run(message.substring(1), Chat::local);
			return false;
		});
		ClientCommandRegistrationCallback.EVENT.register(AbyssalCommands::register);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ConfigManager.saveActive());
	}

	private static void tick(Minecraft mc) {
		while (OPEN_GUI.consumeClick()) {
			if (mc.gui.screen() == null) mc.setScreenAndShow(new ClickGuiScreen());
		}
		Modules.tick(mc);
	}
}
