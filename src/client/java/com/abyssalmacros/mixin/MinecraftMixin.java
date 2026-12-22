package com.abyssalmacros.mixin;

import com.abyssalmacros.Modules;
import com.abyssalmacros.modules.visual.Freecam;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void abyssalmacros$blockPhotoAttack(CallbackInfoReturnable<Boolean> cir) {
		if (Modules.get(Freecam.class).isEnabled()) cir.setReturnValue(false);
	}

	@Inject(method = {"startUseItem", "continueAttack"}, at = @At("HEAD"), cancellable = true)
	private void abyssalmacros$blockPhotoInteraction(CallbackInfo ci) {
		if (Modules.get(Freecam.class).isEnabled()) ci.cancel();
	}
}
