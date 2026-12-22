package com.abyssalmacros.modules.safety;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BetterChatTest {
	@Test
	void catchesCommonCoordinateFormats() {
		assertTrue(BetterChat.looksLikeCoordinates("meet at -150.5 64 202"));
		assertTrue(BetterChat.looksLikeCoordinates("base: 110, -32, +502"));
		assertTrue(BetterChat.looksLikeCoordinates("X: -129 Z: 181"));
		assertTrue(BetterChat.looksLikeCoordinates("x=22, y=16, z=-54"));
	}

	@Test
	void allowsOrdinaryChatWithNumbers() {
		assertFalse(BetterChat.looksLikeCoordinates("Selling 64 logs for 100"));
		assertFalse(BetterChat.looksLikeCoordinates("See you at 12:45"));
		assertFalse(BetterChat.looksLikeCoordinates("MC 26.2 on Java 25"));
	}
}
