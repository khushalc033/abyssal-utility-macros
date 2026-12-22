package com.abyssalmacros.modules.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class PhotoOrbitTest {
	private static final Vec3 EYE = new Vec3(0.5, 64.5, 0.5);

	@Test
	void oversizedOrDownwardRequestsStayInBounds() {
		for (int yaw = 0; yaw < 360; yaw += 15) {
			Vec3 camera = PhotoOrbit.position(EYE, -60, yaw, 500, pos -> true);
			assertTrue(camera.y >= EYE.y);
			assertEquals(4, EYE.distanceTo(camera), 0.0001);
		}
	}

	@Test
	void stopsBeforeFirstWallEvenWithOpenAirBehindIt() {
		Vec3 camera = PhotoOrbit.position(EYE, 0, 0, 4, pos -> pos.getZ() != -2 && pos.getZ() != -4);
		assertEquals(-0.7, camera.z, 0.0001);
	}

	@Test
	void repeatedForwardMotionStillAllowsBackingAway() {
		Vec3 at = EYE;
		for (int i = 0; i < 100; i++) at = PhotoOrbit.move(at, new Vec3(0, 0, 0.25), pos -> pos.getZ() != 2);
		assertTrue(at.z < 1.7);
		Vec3 back = PhotoOrbit.move(at, new Vec3(0, 0, -1), pos -> pos.getZ() != 2);
		assertEquals(at.z - 1, back.z, 0.0001);
	}

	@Test
	void cameraCannotClipAlongWallOrThroughCeiling() {
		Vec3 atWall = new Vec3(0.2, 64.5, 0.5);
		assertEquals(atWall, PhotoOrbit.position(atWall, 0, 0, 3, pos -> pos.getX() >= 0));
		Vec3 underRoof = PhotoOrbit.position(EYE, 80, 0, 4, pos -> pos.getY() < 66);
		assertEquals(65.7, underRoof.y, 0.0001);
	}
}
