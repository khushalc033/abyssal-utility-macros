package com.abyssalmacros.util;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class Keys {
	public static final int NONE = -1;
	private static final String KEYBOARD_PREFIX = "key.keyboard.";
	private static final Map<String, String> ALIASES = Map.of(
		"rshift", "right.shift",
		"lshift", "left.shift",
		"rctrl", "right.control",
		"lctrl", "left.control",
		"ralt", "right.alt",
		"lalt", "left.alt",
		"esc", "escape",
		"return", "enter"
	);

	private Keys() {
	}

	public static Optional<Integer> parse(String input) {
		String name = input.trim().toLowerCase(Locale.ROOT).replace(' ', '.');
		if (name.isEmpty() || name.equals("none")) return Optional.of(NONE);
		String full = name.startsWith(KEYBOARD_PREFIX) ? name : KEYBOARD_PREFIX + ALIASES.getOrDefault(name, name);
		try {
			InputConstants.Key key = InputConstants.getKey(full);
			return key.getType() == InputConstants.Type.KEYSYM && key.getValue() >= 0 ? Optional.of(key.getValue()) : Optional.empty();
		} catch (IllegalArgumentException e) {
			return Optional.empty();
		}
	}

	public static String serialize(int code) {
		return code == NONE ? "" : InputConstants.Type.KEYSYM.getOrCreate(code).getName();
	}

	public static String label(int code) {
		return code == NONE ? "None" : InputConstants.Type.KEYSYM.getOrCreate(code).getDisplayName().getString();
	}
}
