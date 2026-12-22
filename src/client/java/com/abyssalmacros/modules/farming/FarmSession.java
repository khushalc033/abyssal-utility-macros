package com.abyssalmacros.modules.farming;

final class FarmSession {
	enum State { WAITING, READY, EXPIRED }

	private double travel;
	private int idleTicks;

	State tick(double distance, boolean busy, int idleSeconds, int limit) {
		// Count the entire path, not just displacement from the starting block.
		travel += distance;
		if (!Double.isFinite(travel) || travel > limit) return State.EXPIRED;
		if (busy || distance > 0) idleTicks = 0;
		else if (idleTicks < idleSeconds * 20) idleTicks++;
		return idleTicks >= idleSeconds * 20 ? State.READY : State.WAITING;
	}
}
