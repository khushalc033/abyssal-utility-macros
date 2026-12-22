package com.abyssalmacros.util;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

public final class Names {
	private Names() {
	}

	public static String normalize(String text) {
		return text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
	}

	public static String title(String snake) {
		return Arrays.stream(snake.split("_"))
			.filter(word -> !word.isEmpty())
			.map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1).toLowerCase(Locale.ROOT))
			.collect(Collectors.joining(" "));
	}
}
