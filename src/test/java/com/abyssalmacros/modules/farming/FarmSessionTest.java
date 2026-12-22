package com.abyssalmacros.modules.farming;

import static com.abyssalmacros.modules.farming.FarmSession.State.EXPIRED;
import static com.abyssalmacros.modules.farming.FarmSession.State.READY;
import static com.abyssalmacros.modules.farming.FarmSession.State.WAITING;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FarmSessionTest {
	@Test
	void eatingOrMovingRequiresAnotherFullIdlePeriod() {
		FarmSession session = new FarmSession();
		for (int i = 0; i < 100; i++) session.tick(0, false, 5, 8);
		assertEquals(READY, session.tick(0, false, 5, 8));
		assertEquals(WAITING, session.tick(0, true, 5, 8));
		for (int i = 0; i < 99; i++) assertEquals(WAITING, session.tick(0, false, 5, 8));
		assertEquals(READY, session.tick(0, false, 5, 8));
		assertEquals(WAITING, session.tick(0.01, false, 5, 8));
	}

	@Test
	void manyShortWalksCountEvenWhenBusy() {
		FarmSession session = new FarmSession();
		for (int i = 0; i < 16; i++) assertEquals(WAITING, session.tick(0.5, true, 5, 8));
		assertEquals(EXPIRED, session.tick(0.01, false, 5, 8));
		assertEquals(EXPIRED, session.tick(0, false, 5, 8));
	}
}
