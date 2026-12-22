package com.abyssalmacros.ui;

import com.abyssalmacros.AbyssalMacrosClient;
import com.abyssalmacros.Modules;
import com.abyssalmacros.config.ConfigManager;
import com.abyssalmacros.hud.ActiveModulesHud;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.DoubleSetting;
import com.abyssalmacros.setting.EnumSetting;
import com.abyssalmacros.setting.IntSetting;
import com.abyssalmacros.setting.ItemListSetting;
import com.abyssalmacros.setting.KeybindSetting;
import com.abyssalmacros.setting.Setting;
import com.abyssalmacros.setting.StringSetting;
import com.abyssalmacros.util.Keys;
import com.abyssalmacros.util.Names;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class ClickGuiScreen extends Screen {
	private static final int MIN_WIDTH = 132;
	private static final int MAX_WIDTH = 166;
	private static final int WINDOW_GAP = 6;
	private static final int WINDOW_TOP = 34;
	private static final int HEADER_HEIGHT = 18;
	private static final int ROW_HEIGHT = 15;
	private static final int SETTING_HEIGHT = 12;
	private static final int SLIDER_HEIGHT = 22;
	private static final int OPTION_HEIGHT = 12;
	private static final int PADDING = 7;
	private static final int SEARCH_WIDTH = 180;
	private static final int SEARCH_HEIGHT = 16;
	private static final int SEARCH_TOP = 6;
	private static final int SEARCH_MAX_LENGTH = 32;
	private static final int TRACK_HEIGHT = 3;
	private static final int ACCENT_BAR = 2;
	private static final int BANNER_HEIGHT = 14;
	private static final int FOOTER = 17;

	private record Hit(int x, int y, int width, int height, Consumer<Integer> action) {
		boolean contains(double mouseX, double mouseY) {
			return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
		}
	}

	private final List<Hit> hits = new ArrayList<>();
	private final Set<Module> expanded = new HashSet<>();
	private Theme theme = ConfigManager.ui().theme;
	private int windowWidth;
	private int scroll;
	private int maxScroll;
	private String hint;
	private boolean positioningHud;
	private String search = "";
	private boolean searchFocused;
	private Consumer<Integer> capture;
	private String captureLabel = "";
	private StringSetting editing;
	private String editBuffer = "";
	private ConfigManager.Position draggedWindow;
	private boolean draggingHud;
	private Consumer<Double> slider;
	private double pressX;
	private double pressY;
	private double grabX;
	private double grabY;

	public ClickGuiScreen() {
		super(Component.literal("Abyssal"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), theme.overlay);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		hits.clear();
		Font font = Minecraft.getInstance().font;
		if (positioningHud) {
			drawHud(graphics);
			graphics.centeredText(font, "Drag HUD  |  Esc to finish", width / 2, height / 2, theme.text);
			return;
		}
		hint = "Left: toggle   Right: settings   Middle: bind   Star: favourite";
		drawWindows(graphics, font, mouseX, mouseY);
		drawToolbar(graphics, font, mouseX, mouseY);
		graphics.fill(0, height - FOOTER, width, height, theme.background);
		graphics.text(font, font.plainSubstrByWidth(hint, width - 2 * PADDING), PADDING, height - 12, theme.dim, false);
		drawBanner(graphics, font);
	}

	private void drawWindows(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
		int available = width - PADDING * 2 + WINDOW_GAP;
		int columns = Math.clamp(available / (MIN_WIDTH + WINDOW_GAP), 1, Category.values().length);
		windowWidth = Math.min(MAX_WIDTH, available / columns - WINDOW_GAP);
		int left = (width - columns * (windowWidth + WINDOW_GAP) + WINDOW_GAP) / 2;
		int[] nextY = new int[columns];
		Arrays.fill(nextY, WINDOW_TOP);
		int bottom = WINDOW_TOP;
		graphics.enableScissor(0, WINDOW_TOP - 3, width, height - FOOTER);
		for (Category category : Category.values()) {
			List<Module> modules = modulesFor(category);
			if (modules.isEmpty() && (category != Category.FAVOURITES || !search.isEmpty())) continue;
			ConfigManager.Position window = ConfigManager.ui().windows.computeIfAbsent(category.name(), k -> new ConfigManager.Position());
			int column = 0;
			for (int i = 1; i < columns; i++) if (nextY[i] < nextY[column]) column = i;
			if (!window.manual && window != draggedWindow) {
				window.x = left + column * (windowWidth + WINDOW_GAP);
				window.y = nextY[column];
			}
			window.x = Math.clamp(window.x, 0, Math.max(0, width - windowWidth));
			int end = drawWindow(graphics, font, category, modules, window, mouseX, mouseY);
			nextY[column] = end + WINDOW_GAP;
			bottom = Math.max(bottom, end);
		}
		graphics.disableScissor();
		if (bottom == WINDOW_TOP) graphics.centeredText(font, "No matching modules", width / 2, WINDOW_TOP + 10, theme.dim);
		maxScroll = Math.max(0, bottom + FOOTER + WINDOW_GAP - height);
		scroll = Math.min(scroll, maxScroll);
		if (maxScroll > 0) {
			int track = height - WINDOW_TOP - FOOTER;
			int thumb = Math.max(10, track * track / (track + maxScroll));
			int top = WINDOW_TOP + (track - thumb) * scroll / maxScroll;
			graphics.fill(width - 4, top, width - 2, top + thumb, theme.accent);
		}
		// Do not let clipped rows receive clicks through the toolbar or footer.
		hits.add(new Hit(0, 0, width, WINDOW_TOP - 3, button -> {}));
		hits.add(new Hit(0, height - FOOTER, width, FOOTER, button -> {}));
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		if (!positioningHud && draggedWindow == null) scroll = Math.clamp(scroll - (int) Math.round(dy * 20), 0, maxScroll);
		return true;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		pressX = event.x();
		pressY = event.y();
		if (editing != null) commitEdit();
		searchFocused = false;
		for (int i = hits.size() - 1; i >= 0; i--) {
			Hit hit = hits.get(i);
			if (hit.contains(event.x(), event.y())) {
				hit.action().accept(event.button());
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (draggedWindow != null) {
			draggedWindow.manual = true;
			draggedWindow.x = Math.max(0, Math.min((int) (event.x() - grabX), this.width - windowWidth));
			draggedWindow.y = Math.clamp((int) (event.y() - grabY), WINDOW_TOP, height - HEADER_HEIGHT - FOOTER) + scroll;
			return true;
		}
		if (draggingHud) {
			ActiveModulesHud hud = Modules.get(ActiveModulesHud.class);
			ConfigManager.Position at = hud.position(this.width);
			at.x = Math.max(0, Math.min((int) (event.x() - grabX), this.width - hud.scaledWidth()));
			at.y = Math.max(0, Math.min((int) (event.y() - grabY), this.height - hud.scaledHeight()));
			return true;
		}
		if (slider != null) {
			slider.accept(event.x());
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (draggedWindow != null || draggingHud) ConfigManager.saveState();
		if (slider != null) ConfigManager.saveActive();
		draggedWindow = null;
		draggingHud = false;
		slider = null;
		return super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (positioningHud && event.key() == GLFW.GLFW_KEY_ESCAPE) {
			positioningHud = false;
			draggingHud = false;
			ConfigManager.saveState();
			return true;
		}
		if (capture != null) {
			finishCapture(event.key());
			return true;
		}
		if (editing != null) return editKey(event.key());
		if (searchFocused) return searchKey(event.key());
		if (AbyssalMacrosClient.OPEN_GUI.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (editing != null) {
			if (editBuffer.length() < editing.maxLength()) editBuffer += event.codepointAsString();
			return true;
		}
		if (searchFocused) {
			if (search.length() < SEARCH_MAX_LENGTH) search += event.codepointAsString();
			return true;
		}
		return super.charTyped(event);
	}

	private void drawToolbar(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY) {
		graphics.fill(0, 0, width, WINDOW_TOP - 6, theme.background);
		graphics.fill(0, WINDOW_TOP - 6, width, WINDOW_TOP - 5, theme.border);
		int tools = width - PADDING - 126;
		int x = width >= 300 ? 66 : PADDING;
		int pen = PADDING;
		if (x > PADDING) for (int i = 0; i < 7; i++) {
			String glyph = "Abyssal".substring(i, i + 1);
			int wave = (int) Math.round(Math.sin(i * 1.2 + System.nanoTime() / 550000000.0));
			int colour = net.minecraft.util.ARGB.srgbLerp(i / 6f, theme.text, theme.accent);
			graphics.text(font, glyph, pen, SEARCH_TOP + 4 + wave, colour, true);
			pen += font.width(glyph) + 1;
		}
		int searchWidth = Math.min(SEARCH_WIDTH, tools - x - 6);
		graphics.fill(x, SEARCH_TOP, x + searchWidth, SEARCH_TOP + SEARCH_HEIGHT, theme.panel);
		graphics.outline(x, SEARCH_TOP, searchWidth, SEARCH_HEIGHT, searchFocused ? theme.accent : theme.border);
		boolean placeholder = search.isEmpty() && !searchFocused;
		String text = placeholder ? "Search modules..." : search + (searchFocused ? "_" : "");
		graphics.text(font, font.plainSubstrByWidth(text, searchWidth - 10, !placeholder), x + 5, SEARCH_TOP + 4, placeholder ? theme.dim : theme.text, false);
		hits.add(new Hit(x, SEARCH_TOP, searchWidth, SEARCH_HEIGHT, button -> searchFocused = true));
		ActiveModulesHud hud = Modules.get(ActiveModulesHud.class);
		Hit hudHit = new Hit(tools, SEARCH_TOP, 44, SEARCH_HEIGHT, button -> {
			if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) moduleClicked(hud, button);
			if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT && hud.isEnabled()) positioningHud = true;
		});
		hits.add(hudHit);
		if (hudHit.contains(mouseX, mouseY)) hint = "Active Modules HUD   |   Left: toggle   Right: move when on";
		graphics.text(font, "HUD", tools + 1, SEARCH_TOP + 4, hud.isEnabled() ? theme.text : theme.dim, false);
		drawSwitch(graphics, tools + 24, SEARCH_TOP + 4, hud.isEnabled());
		Hit reset = new Hit(PADDING, SEARCH_TOP, x - PADDING, SEARCH_HEIGHT, button -> {
			if (button != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return;
			ConfigManager.ui().windows.values().forEach(window -> window.manual = false);
			scroll = 0;
			ConfigManager.saveState();
		});
		hits.add(reset);
		if (reset.contains(mouseX, mouseY)) hint = "Right-click: reset window positions";
		for (Theme preset : Theme.values()) {
			int at = tools + 47 + preset.ordinal() * 16;
			Hit swatch = new Hit(at, SEARCH_TOP, 15, SEARCH_HEIGHT, button -> {
				theme = ConfigManager.ui().theme = preset;
				ConfigManager.saveState();
			});
			hits.add(swatch);
			boolean hover = swatch.contains(mouseX, mouseY);
			if (hover) hint = "Theme: " + Names.title(preset.name());
			if (preset == theme || hover) graphics.outline(at, SEARCH_TOP + 1, 14, 14, hover ? theme.text : preset.accent);
			graphics.fill(at + 3, SEARCH_TOP + 4, at + 11, SEARCH_TOP + 12, preset.accent);
		}
	}

	private int drawWindow(GuiGraphicsExtractor graphics, Font font, Category category, List<Module> modules, ConfigManager.Position window, int mouseX, int mouseY) {
		int x = window.x;
		int y = window.y - scroll;
		boolean collapsed = window.collapsed && search.isEmpty();
		int body = collapsed ? 0 : Math.max(ROW_HEIGHT, modules.stream().mapToInt(this::rowHeight).sum());
		graphics.fill(x, y, x + windowWidth, y + HEADER_HEIGHT + body, theme.panel);
		graphics.fill(x, y, x + windowWidth, y + HEADER_HEIGHT, theme.hover);
		graphics.outline(x, y, windowWidth, HEADER_HEIGHT + body, theme.border);
		graphics.text(font, category.displayName(), x + PADDING, y + 5, theme.accent, true);
		graphics.text(font, collapsed ? "+" : "-", x + windowWidth - 11, y + 5, theme.text, true);
		hits.add(new Hit(x, y, windowWidth - 16, HEADER_HEIGHT, button -> startWindowDrag(window)));
		hits.add(new Hit(x + windowWidth - 16, y, 16, HEADER_HEIGHT, button -> toggleCollapsed(window)));
		if (collapsed) return window.y + HEADER_HEIGHT;
		int rowY = y + HEADER_HEIGHT;
		if (modules.isEmpty()) graphics.text(font, "Star a module to pin", x + PADDING, rowY + 3, theme.dim, false);
		for (Module module : modules) rowY = drawModule(graphics, font, module, x, rowY, mouseX, mouseY);
		return window.y + HEADER_HEIGHT + body;
	}

	private int drawModule(GuiGraphicsExtractor graphics, Font font, Module module, int x, int y, int mouseX, int mouseY) {
		boolean hovered = mouseX >= x && mouseX < x + windowWidth && mouseY >= y && mouseY < y + ROW_HEIGHT;
		if (hovered) {
			graphics.fill(x, y, x + windowWidth, y + ROW_HEIGHT, theme.hover);
			hint = module.description();
		}
		if (module.isEnabled()) graphics.fill(x, y, x + ACCENT_BAR, y + ROW_HEIGHT, theme.accent);
		graphics.text(font, module.name(), x + 16, y + 3, module.isEnabled() ? theme.accent : theme.text, false);
		drawSwitch(graphics, x + windowWidth - 21, y + 3, module.isEnabled());
		if (module.key() != Keys.NONE) {
			String bind = "[" + Keys.label(module.key()) + "]";
			if (font.width(bind) + font.width(module.name()) < windowWidth - 44) {
				graphics.text(font, bind, x + windowWidth - 24 - font.width(bind), y + 3, theme.dim, false);
			} else if (hovered) hint = bind + " " + hint;
		}
		hits.add(new Hit(x, y, windowWidth, ROW_HEIGHT, button -> moduleClicked(module, button)));
		Hit star = new Hit(x + 2, y, 14, ROW_HEIGHT, button -> {
			if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return;
			module.setFavourite(!module.isFavourite());
			var destination = ConfigManager.ui().windows.get(module.displayCategory().name());
			if (destination != null) destination.collapsed = false;
			ConfigManager.saveActive();
		});
		hits.add(star);
		boolean starring = star.contains(mouseX, mouseY);
		if (starring) hint = module.isFavourite() ? "Return to " + module.category().displayName() : "Move to Favourites";
		graphics.text(font, module.isFavourite() ? "\u2605" : "\u2606", x + 5, y + 3, module.isFavourite() || starring ? 0xFFFFD36F : theme.dim, false);
		int rowY = y + ROW_HEIGHT;
		if (expanded.contains(module)) {
			Hit reset = new Hit(x + 4, rowY, windowWidth - 8, ROW_HEIGHT, button -> {
				if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return;
				module.settings().forEach(Setting::reset);
				ConfigManager.saveActive();
			});
			hits.add(reset);
			boolean over = reset.contains(mouseX, mouseY);
			graphics.fill(x + 4, rowY + 1, x + windowWidth - 4, rowY + 14, over ? theme.hover : theme.background);
			graphics.centeredText(font, "Reset settings", x + windowWidth / 2, rowY + 3, over ? theme.accent : theme.dim);
			rowY += ROW_HEIGHT;
			for (Setting<?> setting : module.settings()) {
				if (setting.visible()) rowY = drawSetting(graphics, font, setting, x, rowY, mouseX, mouseY);
			}
		}
		return rowY;
	}

	private void drawSwitch(GuiGraphicsExtractor graphics, int x, int y, boolean on) {
		int track = on ? theme.accent : theme.border;
		graphics.fill(x + 2, y, x + 14, y + 8, track);
		graphics.fill(x + 1, y + 1, x + 15, y + 7, track);
		graphics.fill(x, y + 2, x + 16, y + 6, track);
		int thumb = x + (on ? 9 : 1);
		int colour = on ? theme.background : theme.dim;
		graphics.fill(thumb + 1, y + 1, thumb + 5, y + 7, colour);
		graphics.fill(thumb, y + 2, thumb + 6, y + 6, colour);
	}

	private int drawSetting(GuiGraphicsExtractor graphics, Font font, Setting<?> setting, int x, int y, int mouseX, int mouseY) {
		int right = x + windowWidth - PADDING;
		int labelWidth = windowWidth - PADDING * 2;
		if (setting instanceof BoolSetting) labelWidth -= 20;
		else if (!(setting instanceof StringSetting || setting instanceof EnumSetting<?>)) labelWidth -= font.width(setting.format()) + 4;
		String label = switch (setting.name()) {
			case "Disable On Fly / Dismount" -> "Disable on Fly";
			case "Omnidirectional" -> "All Directions";
			case "Keep Sprint While Eating" -> "While Eating";
			case "Pause On GUI Open" -> "Pause in Menus";
			case "Cooldown Sync" -> "Wait for Cooldown";
			case "Button" -> "Mouse Button";
			case "Mode" -> "Click Style";
			default -> setting.name();
		};
		if (font.width(label) > labelWidth) {
			if (mouseX >= x && mouseX < x + windowWidth && mouseY >= y && mouseY < y + SETTING_HEIGHT) hint = label;
			label = font.plainSubstrByWidth(label, labelWidth - font.width("...")) + "...";
		}
		graphics.text(font, label, x + PADDING, y + 3, theme.dim, false);
		switch (setting) {
			case BoolSetting bool -> {
				drawSwitch(graphics, right - 16, y + 2, bool.get());
				hits.add(new Hit(x, y, windowWidth, SETTING_HEIGHT, button -> {
					if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
						bool.toggle();
						ConfigManager.saveActive();
					}
				}));
			}
			case EnumSetting<?> choice -> {
				valueText(graphics, font, choice.format(), theme.text, right, y + SETTING_HEIGHT + 2);
				hits.add(new Hit(x, y, windowWidth, SLIDER_HEIGHT, button -> {
					if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
						choice.cycle(button == GLFW.GLFW_MOUSE_BUTTON_LEFT ? 1 : -1);
						ConfigManager.saveActive();
					}
				}));
			}
			case KeybindSetting key -> {
				valueText(graphics, font, key.format(), theme.text, right, y + 3);
				hits.add(new Hit(x, y, windowWidth, SETTING_HEIGHT, button -> {
					if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) startCapture(setting.name(), key::set);
				}));
			}
			case IntSetting ints -> drawSlider(graphics, font, setting, x, y, ints.min(), ints.max(), ints.get(), value -> ints.set((int) Math.round(value)));
			case DoubleSetting doubles -> drawSlider(graphics, font, setting, x, y, doubles.min(), doubles.max(), doubles.get(), doubles::set);
			case ItemListSetting list -> {
				valueText(graphics, font, list.format(), theme.text, right, y + 3);
				int optionY = y + SETTING_HEIGHT;
				for (String option : list.options()) {
					boolean on = list.contains(option);
					String itemLabel = Names.title(ItemListSetting.shortName(option));
					int box = x + PADDING + 2;
					graphics.fill(box, optionY + 2, box + 8, optionY + 10, on ? theme.accent : theme.background);
					if (on) {
						graphics.fill(box + 1, optionY + 5, box + 3, optionY + 7, theme.background);
						graphics.fill(box + 3, optionY + 7, box + 5, optionY + 9, theme.background);
						graphics.fill(box + 4, optionY + 5, box + 6, optionY + 7, theme.background);
						graphics.fill(box + 5, optionY + 3, box + 7, optionY + 5, theme.background);
					} else graphics.outline(box, optionY + 2, 8, 8, theme.border);
					if (mouseX >= x && mouseX < x + windowWidth && mouseY >= optionY && mouseY < optionY + OPTION_HEIGHT) hint = option;
					graphics.text(font, font.plainSubstrByWidth(itemLabel, windowWidth - 28), box + 12, optionY + 2, on ? theme.text : theme.dim, false);
					hits.add(new Hit(x, optionY, windowWidth, OPTION_HEIGHT, button -> {
						if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
							list.toggle(option);
							ConfigManager.saveActive();
						}
					}));
					optionY += OPTION_HEIGHT;
				}
			}
			case StringSetting text -> {
				boolean active = editing == text;
				String shown = active ? editBuffer + "_" : text.format();
				graphics.text(font, font.plainSubstrByWidth(shown, windowWidth - PADDING * 2 - 4, active), x + PADDING + 4, y + SETTING_HEIGHT + 2, active ? theme.accent : theme.text, false);
				hits.add(new Hit(x, y, windowWidth, SLIDER_HEIGHT, button -> {
					if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) beginEdit(text);
				}));
			}
			default -> {
			}
		}
		return y + settingHeight(setting);
	}

	private void drawSlider(GuiGraphicsExtractor graphics, Font font, Setting<?> setting, int x, int y, double min, double max, double value, Consumer<Double> apply) {
		int trackX = x + PADDING;
		int trackWidth = windowWidth - PADDING * 2;
		int trackY = y + SETTING_HEIGHT + 5;
		int filled = (int) Math.round((value - min) / (max - min) * trackWidth);
		valueText(graphics, font, setting.format(), theme.text, x + windowWidth - PADDING, y + 3);
		graphics.fill(trackX, trackY, trackX + trackWidth, trackY + TRACK_HEIGHT, theme.border);
		graphics.fill(trackX, trackY, trackX + filled, trackY + TRACK_HEIGHT, theme.accent);
		hits.add(new Hit(x, y + SETTING_HEIGHT, windowWidth, SLIDER_HEIGHT - SETTING_HEIGHT, button -> {
			if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return;
			slider = mouseX -> apply.accept(min + Math.max(0, Math.min(1, (mouseX - trackX) / trackWidth)) * (max - min));
			slider.accept(pressX);
		}));
	}

	private void drawHud(GuiGraphicsExtractor graphics) {
		ActiveModulesHud hud = Modules.get(ActiveModulesHud.class);
		if (!hud.isEnabled()) {
			positioningHud = false;
			return;
		}
		hud.render(graphics);
		ConfigManager.Position at = hud.position(graphics.guiWidth());
		int width = hud.scaledWidth();
		int height = hud.scaledHeight();
		graphics.outline(at.x - 1, at.y - 1, width + 2, height + 2, theme.accent);
		hits.add(new Hit(at.x, at.y, width, height, button -> {
			if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return;
			draggingHud = true;
			grabX = pressX - at.x;
			grabY = pressY - at.y;
		}));
	}

	private void drawBanner(GuiGraphicsExtractor graphics, Font font) {
		String message = capture != null
			? "Press a key for " + captureLabel + "  |  Esc cancels  |  Backspace clears"
			: editing != null ? "Editing " + editing.name() + "  |  Enter saves  |  Esc cancels" : null;
		if (message == null) return;
		int width = font.width(message) + PADDING * 2;
		int x = (graphics.guiWidth() - width) / 2;
		int y = SEARCH_TOP + SEARCH_HEIGHT + 6;
		graphics.fill(x, y, x + width, y + BANNER_HEIGHT, theme.background);
		graphics.outline(x, y, width, BANNER_HEIGHT, theme.accent);
		graphics.text(font, message, x + PADDING, y + 3, theme.text, false);
	}

	private void valueText(GuiGraphicsExtractor graphics, Font font, String text, int color, int right, int y) {
		graphics.text(font, text, right - font.width(text), y, color, false);
	}

	private void moduleClicked(Module module, int button) {
		if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
			module.toggle();
			ConfigManager.saveActive();
		} else if (button == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			if (!expanded.remove(module)) expanded.add(module);
		} else if (button == GLFW.GLFW_MOUSE_BUTTON_MIDDLE) {
			startCapture(module.name(), module::setKey);
		}
	}

	private void startWindowDrag(ConfigManager.Position window) {
		draggedWindow = window;
		grabX = pressX - window.x;
		grabY = pressY - (window.y - scroll);
	}

	private void toggleCollapsed(ConfigManager.Position window) {
		window.collapsed = !window.collapsed;
		ConfigManager.saveState();
	}

	private void startCapture(String label, Consumer<Integer> action) {
		capture = action;
		captureLabel = label;
		searchFocused = false;
	}

	private void finishCapture(int key) {
		Consumer<Integer> action = capture;
		capture = null;
		if (key == GLFW.GLFW_KEY_ESCAPE) return;
		action.accept(key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE ? Keys.NONE : key);
		ConfigManager.saveActive();
	}

	private void beginEdit(StringSetting setting) {
		editing = setting;
		editBuffer = setting.get();
	}

	private void commitEdit() {
		editing.parse(editBuffer);
		editing = null;
		ConfigManager.saveActive();
	}

	private boolean editKey(int key) {
		if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
			commitEdit();
		} else if (key == GLFW.GLFW_KEY_ESCAPE) {
			editing = null;
		} else if (key == GLFW.GLFW_KEY_BACKSPACE && !editBuffer.isEmpty()) {
			editBuffer = editBuffer.substring(0, editBuffer.length() - 1);
		}
		return true;
	}

	private boolean searchKey(int key) {
		if (key == GLFW.GLFW_KEY_ESCAPE) {
			if (search.isEmpty()) searchFocused = false;
			else search = "";
		} else if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
			search = search.substring(0, search.length() - 1);
		} else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
			searchFocused = false;
		}
		return true;
	}

	private List<Module> modulesFor(Category category) {
		String query = Names.normalize(search);
		return Modules.all().stream().filter(module -> module.displayCategory() == category && module.id().contains(query))
			.sorted(Comparator.comparing(Module::name)).toList();
	}

	private int rowHeight(Module module) {
		int height = ROW_HEIGHT;
		if (expanded.contains(module)) {
			height += ROW_HEIGHT;
			for (Setting<?> setting : module.settings()) {
				if (setting.visible()) height += settingHeight(setting);
			}
		}
		return height;
	}

	private static int settingHeight(Setting<?> setting) {
		return switch (setting) {
			case IntSetting ints -> SLIDER_HEIGHT;
			case DoubleSetting doubles -> SLIDER_HEIGHT;
			case EnumSetting<?> choice -> SLIDER_HEIGHT;
			case StringSetting text -> SLIDER_HEIGHT;
			case ItemListSetting list -> SETTING_HEIGHT + list.options().size() * OPTION_HEIGHT;
			default -> SETTING_HEIGHT;
		};
	}

}
