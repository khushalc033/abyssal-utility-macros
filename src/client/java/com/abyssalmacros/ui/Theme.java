package com.abyssalmacros.ui;

public enum Theme {
	BLUE_OCEAN(0x0A1118, 0x0F1B29, 0x00B4D8, 0x1E3A5F, 0xE0F4FF, 0x90B2CF, 0x15293D),
	ABYSS(0x040915, 0x0B1327, 0x668FFF, 0x293E70, 0xEFF4FF, 0xA2B5DC, 0x18284A),
	PEARL(0x181713, 0x24211C, 0xF3D68C, 0x5E513E, 0xFFF9EC, 0xCDBFA7, 0x383126),
	REEF(0x190E17, 0x291722, 0xFF7185, 0x653248, 0xFFF3F6, 0xDBA6B7, 0x401F30),
	GLACIER(0x101317, 0x1D2127, 0xF1FAFF, 0x475563, 0xF4F7FB, 0xAEBAC7, 0x303942);

	public final int background, panel, accent, border, text, dim, hover, overlay, hudPanel;

	Theme(int background, int panel, int accent, int border, int text, int dim, int hover) {
		this.background = 0xFF000000 | background;
		this.panel = 0xFF000000 | panel;
		this.accent = 0xFF000000 | accent;
		this.border = 0xFF000000 | border;
		this.text = 0xFF000000 | text;
		this.dim = 0xFF000000 | dim;
		this.hover = 0xFF000000 | hover;
		overlay = 0xC8000000 | background;
		hudPanel = 0xB8000000 | panel;
	}
}
