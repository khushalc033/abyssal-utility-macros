package com.abyssalmacros.hud;

import com.abyssalmacros.Modules;
import com.abyssalmacros.config.ConfigManager;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.DoubleSetting;
import com.abyssalmacros.setting.StringSetting;
import com.abyssalmacros.ui.Theme;
import com.abyssalmacros.util.Keys;
import java.util.Comparator;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class ActiveModulesHud extends Module {
	private static final Identifier ID = Identifier.fromNamespaceAndPath("abyssalmacros", "active_modules");
	private static final int LINE_HEIGHT = 10;
	private static final int PADDING = 4;
	private static final int MARGIN = 6;
	private static final int ACCENT_BAR = 2;

	private final DoubleSetting scale = new DoubleSetting("Scale", 1.0, 0.5, 2.0, 0.05);
	private final BoolSetting showKeybinds = new BoolSetting("Show Keybinds", true);
	private final BoolSetting showTitle = new BoolSetting("Show Title", true);
	private final StringSetting title = new StringSetting("Title", "Active Modules", 32);
	private int width;
	private int height;

	public ActiveModulesHud() {
		super("Active Modules HUD", "Draggable on-screen list of the modules that are currently enabled.", Category.VISUALS);
		title.visibleWhen(showTitle::get);
		register(scale, showKeybinds, showTitle, title);
	}

	@Override
	public void init() {
		HudElementRegistry.addLast(ID, (graphics, delta) -> {
			if (Minecraft.getInstance().gui.screen() == null) render(graphics);
		});
	}

	public int scaledWidth() {
		return Math.round(width * scale.get().floatValue());
	}

	public int scaledHeight() {
		return Math.round(height * scale.get().floatValue());
	}

	public ConfigManager.Position position(int guiWidth) {
		ConfigManager.Position at = ConfigManager.ui().hud;
		if (at == null) {
			at = new ConfigManager.Position(guiWidth - scaledWidth() - MARGIN, MARGIN);
			ConfigManager.ui().hud = at;
		}
		return at;
	}

	public void render(GuiGraphicsExtractor graphics) {
		if (!isEnabled()) return;
		Font font = Minecraft.getInstance().font;
		List<Module> active = Modules.all().stream()
			.filter(module -> module != this && module.isEnabled())
			.sorted(Comparator.comparingInt((Module module) -> module.name().length()).reversed().thenComparing(Module::name))
			.toList();
		boolean showHeader = showTitle.get() && !title.get().isBlank();
		int textWidth = showHeader ? font.width(title.get()) : 0;
		for (Module module : active) textWidth = Math.max(textWidth, lineWidth(font, module));
		width = textWidth + ACCENT_BAR + PADDING * 2;
		height = PADDING * 2 + (showHeader ? LINE_HEIGHT : 0) + active.size() * LINE_HEIGHT;
		if (active.isEmpty() && !showHeader) return;
		ConfigManager.Position at = position(graphics.guiWidth());
		at.x = Math.clamp(at.x, 0, Math.max(0, graphics.guiWidth() - scaledWidth()));
		at.y = Math.clamp(at.y, 0, Math.max(0, graphics.guiHeight() - scaledHeight()));
		Theme theme = ConfigManager.ui().theme;
		graphics.pose().pushMatrix();
		graphics.pose().translate(at.x, at.y);
		graphics.pose().scale(scale.get().floatValue(), scale.get().floatValue());
		graphics.fill(0, 0, width, height, theme.hudPanel);
		graphics.fill(0, 0, ACCENT_BAR, height, theme.accent);
		int line = PADDING;
		if (showHeader) {
			graphics.text(font, title.get(), ACCENT_BAR + PADDING, line, theme.accent, true);
			line += LINE_HEIGHT;
		}
		for (Module module : active) {
			graphics.text(font, module.name(), ACCENT_BAR + PADDING, line, theme.text, true);
			if (showKeybinds.get() && module.key() != Keys.NONE) {
				String bind = "[" + Keys.label(module.key()) + "]";
				graphics.text(font, bind, width - PADDING - font.width(bind), line, theme.dim, true);
			}
			line += LINE_HEIGHT;
		}
		graphics.pose().popMatrix();
	}

	private int lineWidth(Font font, Module module) {
		int nameWidth = font.width(module.name());
		if (!showKeybinds.get() || module.key() == Keys.NONE) return nameWidth;
		return nameWidth + font.width("[" + Keys.label(module.key()) + "]") + PADDING;
	}
}
