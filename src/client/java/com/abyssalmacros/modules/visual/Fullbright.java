package com.abyssalmacros.modules.visual;

import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.IntSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.world.effect.MobEffects;

public final class Fullbright extends Module {
	private final IntSetting intensity = new IntSetting("Intensity %", 100, 10, 100);

	public Fullbright() {
		super("Fullbright", "Brightens the lightmap without changing vanilla gamma or status effects.", Category.VISUALS);
		register(intensity);
	}

	public void brighten(LightmapRenderState state) {
		var player = Minecraft.getInstance().player;
		if (!isEnabled() || player == null || player.hasEffect(MobEffects.DARKNESS) || player.hasEffect(MobEffects.BLINDNESS)) return;
		state.nightVisionEffectIntensity = Math.max(state.nightVisionEffectIntensity, intensity.get() / 100f);
	}
}
