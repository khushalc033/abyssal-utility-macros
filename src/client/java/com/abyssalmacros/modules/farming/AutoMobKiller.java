package com.abyssalmacros.modules.farming;

import com.abyssalmacros.Modules;
import com.abyssalmacros.command.Chat;
import com.abyssalmacros.mixin.MinecraftAccessor;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.modules.player.AutoEat;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.IntSetting;
import com.abyssalmacros.setting.ItemListSetting;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class AutoMobKiller extends Module {
	private static final List<String> TYPES = List.of("blaze", "bogged", "cave_spider", "creeper", "drowned",
		"enderman", "guardian", "husk", "magma_cube", "skeleton", "slime", "spider", "stray", "witch",
		"wither_skeleton", "zombie", "zombified_piglin");
	private final ItemListSetting mobs = new ItemListSetting("Mobs", TYPES, Set.of("zombie", "skeleton", "spider"));
	private final IntSetting idle = new IntSetting("Idle Seconds", 5, 2, 60);
	private final BoolSetting autoTurn = new BoolSetting("Auto Turn", true);
	private final IntSetting travel = new IntSetting("Travel Limit", 8, 5, 10);
	private FarmSession session;
	private LocalPlayer owner;
	private ClientLevel level;
	private Vec3 previous;
	private float yaw;
	private float pitch;

	public AutoMobKiller() {
		super("Auto-Mob Killer", "While stationary, face and hit visible selected mobs in reach.", Category.FARMING);
		register(autoTurn, idle, travel, mobs);
	}

	@Override
	public boolean rememberEnabled() {
		return false;
	}

	@Override
	protected void onEnable() {
		Minecraft mc = Minecraft.getInstance();
		owner = mc.player;
		level = mc.level;
		session = new FarmSession();
		if (owner != null) rememberPose();
	}

	private void rememberPose() {
		previous = owner.position();
		yaw = owner.getYRot();
		pitch = owner.getXRot();
	}

	@Override
	protected void onDisable() {
		owner = null;
		level = null;
	}

	@Override
	public void onTick() {
		Minecraft mc = Minecraft.getInstance();
		if (owner == null || owner != mc.player || level == null || level != mc.level || mc.gameMode == null
			|| !owner.isAlive() || owner.isSpectator() || owner.isPassenger() || mc.getCameraEntity() != owner) {
			setEnabled(false);
			return;
		}
		boolean busy = mc.gui.screen() != null || mc.isPaused() || !owner.onGround() || owner.hurtTime > 0
			|| owner.getYRot() != yaw || owner.getXRot() != pitch || owner.input.getMoveVector().lengthSquared() > 0
			|| mc.options.keyJump.isDown() || mc.options.keyUse.isDown() || mc.options.keyAttack.isDown()
			|| owner.isUsingItem() || Modules.get(AutoEat.class).isEating()
			|| level.players().stream().anyMatch(p -> p != owner && p.distanceToSqr(owner) <= 64);
		FarmSession.State state = session.tick(previous.distanceTo(owner.position()), busy, idle.get(), travel.get());
		rememberPose();
		if (state == FarmSession.State.EXPIRED) {
			setEnabled(false);
			Chat.local(Chat.info("Auto-Mob Killer off: travel limit exceeded. Re-enable at your farm."));
			return;
		}
		if (state != FarmSession.State.READY || owner.getAttackStrengthScale(0) < 1) return;
		if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof Mob target)
			|| !allowed(target) || !owner.isWithinEntityInteractionRange(target, 0) || !visible(hit.getLocation())) {
			if (autoTurn.get()) faceNearest();
			return;
		}

		var weapon = owner.getMainHandItem();
		if (weapon.has(DataComponents.PIERCING_WEAPON)) return;
		// A vanilla sword sweep could still hit a protected mob beside the target.
		if (weapon.is(ItemTags.SWORDS) && !level.getEntitiesOfClass(LivingEntity.class,
			target.getBoundingBox().inflate(1.0, 0.25, 1.0), other -> other != owner && other != target && !allowed(other)).isEmpty()) return;
		((MinecraftAccessor) mc).abyssalmacros$startAttack();
	}

	private boolean visible(Vec3 point) {
		Vec3 eye = owner.getEyePosition();
		return eye.distanceToSqr(point) <= 9 && level.clip(new ClipContext(eye, point,
			ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner)).getType() == HitResult.Type.MISS;
	}

	private void faceNearest() {
		Vec3 best = null;
		double nearest = Double.MAX_VALUE;
		for (Mob mob : level.getEntitiesOfClass(Mob.class, owner.getBoundingBox().inflate(3), this::allowed)) {
			if (!owner.isWithinEntityInteractionRange(mob, 0) || owner.distanceToSqr(mob) >= nearest) continue;
			// Try the torso first, then the feet through a farm opening.
			Vec3 point = mob.getBoundingBox().getCenter();
			if (!visible(point)) point = mob.position().add(0, 0.15, 0);
			if (!visible(point)) continue;
			best = point;
			nearest = owner.distanceToSqr(mob);
		}
		if (best == null) return;
		owner.lookAt(EntityAnchorArgument.Anchor.EYES, best);
		rememberPose(); // Only manual turns restart the idle timer. Vanilla must confirm the hit next tick.
	}

	private boolean allowed(LivingEntity entity) {
		if (!(entity instanceof Mob mob) || !(mob instanceof Enemy) || !mob.isAlive() || !mob.isAttackable()
			|| mob.hasCustomName() || mob.isInvisible() || mob.isAlliedTo(owner)) return false;
		var id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
		return id.getNamespace().equals("minecraft") && TYPES.contains(id.getPath()) && mobs.contains(id.getPath());
	}
}
