package com.abyssalmacros.modules.safety;

import com.abyssalmacros.command.Chat;
import com.abyssalmacros.config.ConfigManager;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.IntSetting;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public final class AutoReconnect extends Module {
	private static final int TICKS_PER_SECOND = 20;

	private final IntSetting reconnectDelay = new IntSetting("Reconnect Delay", 5, 1, 60);
	private final IntSetting maxRetries = new IntSetting("Max Retries", 0, 0, 100);
	private final BoolSetting hideInSingleplayer = new BoolSetting("Hide In Singleplayer", true);
	private ServerData lastServer;
	private boolean lastSessionSingleplayer;
	private Screen armedScreen;
	private int countdown = -1;
	private int retries;

	public AutoReconnect() {
		super("Auto-Reconnect", "Counts down on the disconnect screen, then rejoins the last multiplayer server.", Category.PLAYER);
		register(reconnectDelay, maxRetries, hideInSingleplayer);
	}

	@Override
	public void init() {
		ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
			if (!isEnabled() || !(screen instanceof DisconnectedScreen) || screen == armedScreen) return;
			armedScreen = screen;
			countdown = eligible() ? reconnectDelay.get() * TICKS_PER_SECOND : -1;
			ScreenEvents.afterExtract(screen).register(this::renderCountdown);
		});
	}

	@Override
	protected void onDisable() {
		armedScreen = null;
		countdown = -1;
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && mc.level != null) {
			retries = 0;
			lastSessionSingleplayer = mc.hasSingleplayerServer();
			if (mc.getCurrentServer() != null) lastServer = mc.getCurrentServer();
		}
		Screen screen = mc.gui.screen();
		if (countdown < 0 || screen != armedScreen || !(screen instanceof DisconnectedScreen)) return;
		if (countdown > 0) {
			countdown--;
			return;
		}
		countdown = -1;
		retries++;
		Chat.local(Chat.info("Auto-Reconnect: rejoining " + lastServer.name + " (attempt " + retries + ")."));
		ConnectScreen.startConnecting(screen, mc, ServerAddress.parseString(lastServer.ip), lastServer, false, null);
	}

	private boolean eligible() {
		if (lastServer == null || (hideInSingleplayer.get() && lastSessionSingleplayer)) return false;
		return maxRetries.get() == 0 || retries < maxRetries.get();
	}

	private void renderCountdown(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float tickDelta) {
		if (countdown < 0) return;
		int seconds = (countdown + TICKS_PER_SECOND - 1) / TICKS_PER_SECOND;
		String attempts = maxRetries.get() == 0 ? "" : " (attempt " + (retries + 1) + " of " + maxRetries.get() + ")";
		graphics.centeredText(Minecraft.getInstance().font, "Auto-Reconnect in " + seconds + "s" + attempts, graphics.guiWidth() / 2, graphics.guiHeight() - 24, ConfigManager.ui().theme.accent);
	}
}
