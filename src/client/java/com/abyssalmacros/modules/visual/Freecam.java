package com.abyssalmacros.modules.visual;

import com.abyssalmacros.Modules;
import com.abyssalmacros.command.Chat;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.modules.player.AutoEat;
import com.abyssalmacros.setting.DoubleSetting;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;

public final class Freecam extends Module {
	private final DoubleSetting distance = new DoubleSetting("Distance", 3, 1, 4, 0.1);
	private final DoubleSetting speed = new DoubleSetting("Flight Speed", 0.25, 0.05, 0.6, 0.05);
	private Vec3 camera;
	private Vec3 previousCamera;
	private Input controls = Input.EMPTY;
	private LocalPlayer subject;
	private CameraType previous;
	private Vec3 origin;
	private float yaw;
	private float pitch;

	public Freecam() {
		super("Freecam", "Fly with WASD, jump and sneak. Mouse looks around. Toggle to return.", Category.VISUALS);
		register(distance, speed);
	}

	@Override
	public boolean rememberEnabled() {
		return false;
	}

	@Override
	protected void onEnable() {
		Minecraft mc = Minecraft.getInstance();
		subject = mc.player;
		if (subject == null || mc.level == null || subject.isUsingItem() || Modules.get(AutoEat.class).isEating()) {
			setEnabled(false);
			return;
		}
		origin = subject.position();
		yaw = subject.getYRot();
		pitch = 15;
		controls = Input.EMPTY;
		previousCamera = camera = PhotoOrbit.position(subject.getEyePosition(), pitch, yaw, distance.get(), this::open);
		previous = mc.options.getCameraType();
		if (mc.gameMode != null && mc.gameMode.isDestroying()) mc.gameMode.stopDestroyBlock();
		mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		Chat.local(Chat.info("Freecam: WASD, jump/sneak, mouse. F1 hides HUD, F2 captures. Toggle off to return."));
	}

	@Override
	protected void onDisable() {
		if (previous != null) Minecraft.getInstance().options.setCameraType(previous);
		previous = null;
		subject = null;
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != subject || mc.level != subject.level() || mc.getCameraEntity() != subject
			|| !subject.isAlive() || subject.isSleeping() || subject.isSpectator() || subject.isPassenger()
			|| subject.hurtTime > 0 || subject.position().distanceToSqr(origin) > 0.01
			|| mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
			setEnabled(false);
			return;
		}
		previousCamera = camera;
		if (mc.gui.screen() != null) return;
		int forward = (controls.forward() ? 1 : 0) - (controls.backward() ? 1 : 0);
		int right = (controls.right() ? 1 : 0) - (controls.left() ? 1 : 0);
		int up = (controls.jump() ? 1 : 0) - (controls.shift() ? 1 : 0);
		Vec3 motion = Vec3.directionFromRotation(pitch, yaw).scale(forward)
			.add(Vec3.directionFromRotation(0, yaw + 90).scale(right)).add(0, up, 0).normalize().scale(speed.get());
		Vec3 eye = subject.getEyePosition();
		Vec3 offset = camera.add(motion).subtract(eye);
		if (offset.lengthSqr() > 256) motion = eye.add(offset.normalize().scale(16)).subtract(camera);
		camera = PhotoOrbit.move(camera, motion, this::open);
		if (!open(BlockPos.containing(camera))) setEnabled(false);
	}

	public void steer(Input input) {
		controls = input;
	}

	public boolean turn(LocalPlayer player, double dx, double dy) {
		if (!isEnabled() || player != subject) return false;
		yaw += (float) dx * 0.15F;
		pitch = Math.clamp(pitch + (float) dy * 0.15F, -90, 90);
		return true;
	}

	public float yaw() {
		return yaw;
	}

	public float pitch() {
		return pitch;
	}

	public Vec3 position(float partialTicks) {
		return previousCamera.lerp(camera, partialTicks);
	}

	private boolean open(BlockPos pos) {
		var level = subject.level();
		return level.getChunkSource().hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()))
			&& level.getBlockState(pos).isAir();
	}
}
