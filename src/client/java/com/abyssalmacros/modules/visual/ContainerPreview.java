package com.abyssalmacros.modules.visual;

import com.abyssalmacros.config.ConfigManager;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class ContainerPreview extends Module {
	private final BoolSetting shift = new BoolSetting("Require Shift", true);

	public ContainerPreview() {
		super("Container Preview", "Hold Shift over a stored container to see its contents.", Category.VISUALS);
		register(shift);
	}

	public boolean draw(GuiGraphicsExtractor graphics, ItemStack stack, int mouseX, int mouseY) {
		if (!isEnabled()) return false;
		var contents = stack.get(DataComponents.CONTAINER);
		if (contents == null) return false;
		var mc = Minecraft.getInstance();
		if (shift.get() && !InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
			&& !InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT)) return false;
		var items = contents.allItemsCopyStream().limit(28).toList();
		var theme = ConfigManager.ui().theme;
		int x = Math.clamp(mouseX + 10, 2, graphics.guiWidth() - 172);
		int y = mouseY >= 80 ? mouseY - 78 : mouseY + 12;
		graphics.nextStratum();
		graphics.fill(x, y, x + 170, y + 73, theme.panel);
		graphics.outline(x, y, 170, 73, theme.border);
		String title = stack.getHoverName().getString() + (items.size() > 27 ? " (first 27)" : "");
		graphics.text(mc.font, mc.font.plainSubstrByWidth(title, 162), x + 4, y + 4, theme.accent, false);
		for (int i = 0; i < 27; i++) {
			int sx = x + 5 + i % 9 * 18;
			int sy = y + 16 + i / 9 * 18;
			graphics.fill(sx, sy, sx + 17, sy + 17, theme.background);
			if (i >= items.size() || items.get(i).isEmpty()) continue;
			graphics.item(items.get(i), sx, sy);
			graphics.itemDecorations(mc.font, items.get(i), sx, sy);
		}
		return true;
	}
}
