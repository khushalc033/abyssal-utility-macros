package com.abyssalmacros.mixin;

import com.abyssalmacros.Modules;
import com.abyssalmacros.modules.visual.Fullbright;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapMixin {
	@Inject(method = "extract", at = @At("TAIL"))
	private void abyssalmacros$brighten(LightmapRenderState state, float partialTicks, CallbackInfo ci) {
		if (state.needsUpdate) Modules.get(Fullbright.class).brighten(state);
	}
}
