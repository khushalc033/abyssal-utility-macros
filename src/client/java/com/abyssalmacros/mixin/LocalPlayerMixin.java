package com.abyssalmacros.mixin;

import com.abyssalmacros.Modules;
import com.abyssalmacros.modules.player.Sprint;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@Shadow
	protected abstract boolean isSprintingPossible(boolean allowedInShallowWater);

	@Inject(method = "shouldStopRunSprinting", at = @At("HEAD"), cancellable = true)
	private void abyssalmacros$omnidirectionalSprint(CallbackInfoReturnable<Boolean> cir) {
		LocalPlayer self = (LocalPlayer) (Object) this;
		if (Modules.get(Sprint.class).omnidirectionalMovement(self)) {
			cir.setReturnValue(!isSprintingPossible(self.getAbilities().flying) || self.horizontalCollision && !self.minorHorizontalCollision);
		}
	}

	@Inject(method = "isSlowDueToUsingItem", at = @At("HEAD"), cancellable = true)
	private void abyssalmacros$keepSprintWhileEating(CallbackInfoReturnable<Boolean> cir) {
		if (Modules.get(Sprint.class).keepsSprintWhileEating()) cir.setReturnValue(false);
	}
}
