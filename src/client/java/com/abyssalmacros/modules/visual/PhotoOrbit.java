package com.abyssalmacros.modules.visual;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class PhotoOrbit {
	private static final double CLEARANCE = 0.3;

	private PhotoOrbit() {
	}

	static Vec3 position(Vec3 eye, float pitch, float yaw, double distance, Predicate<BlockPos> open) {
		Vec3 offset = Vec3.directionFromRotation(Math.clamp(pitch, 0, 80), yaw).scale(-Math.clamp(distance, 0, 4));
		return move(eye, offset, open);
	}

	static Vec3 move(Vec3 eye, Vec3 offset, Predicate<BlockPos> open) {
		Vec3 end = eye.add(offset);
		// Sweep the camera's near plane, not just a single ray through its centre.
		for (BlockPos block : BlockPos.betweenClosed(new AABB(eye, end).inflate(CLEARANCE))) {
			if (open.test(block)) continue;
			AABB obstacle = new AABB(block).inflate(CLEARANCE);
			if (obstacle.distanceToSqr(eye) == 0) {
				// Allow backing away when touching a wall, never travelling deeper into it.
				if ((eye.x <= obstacle.minX && end.x < eye.x) || (eye.x >= obstacle.maxX && end.x > eye.x)
					|| (eye.y <= obstacle.minY && end.y < eye.y) || (eye.y >= obstacle.maxY && end.y > eye.y)
					|| (eye.z <= obstacle.minZ && end.z < eye.z) || (eye.z >= obstacle.maxZ && end.z > eye.z)) continue;
				return eye;
			}
			var hit = obstacle.clip(eye, end);
			if (hit.isPresent()) {
				double length = eye.distanceTo(hit.get());
				end = length <= 0.00005 ? eye : eye.lerp(hit.get(), 1 - 0.00005 / length);
			}
		}
		return end;
	}
}
