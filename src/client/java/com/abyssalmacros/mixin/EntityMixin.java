package com.abyssalmacros.mixin;

import com.abyssalmacros.Modules;
import com.abyssalmacros.modules.visual.Freecam;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void abyssalmacros$photoLook(double dx, double dy, CallbackInfo ci) {
		if ((Object) this instanceof LocalPlayer player && Modules.get(Freecam.class).turn(player, dx, dy)) ci.cancel();
	}
}
