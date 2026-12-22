package com.abyssalmacros.modules.automation;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;

public final class InventoryTweaks extends Module {
	private final BoolSetting drag = new BoolSetting("Shift Drag", true);
	private final BoolSetting wheel = new BoolSetting("Shift Scroll", true);

	public InventoryTweaks() {
		super("Inventory Tweaks", "Shift-drag or Shift-scroll stacks.", Category.AUTOMATION);
		register(drag, wheel);
	}

	public boolean dragEnabled() {
		return isEnabled() && drag.get();
	}

	public boolean wheelEnabled() {
		return isEnabled() && wheel.get();
	}
}
