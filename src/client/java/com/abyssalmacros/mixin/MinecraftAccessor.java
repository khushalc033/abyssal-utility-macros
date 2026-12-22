package com.abyssalmacros.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
	@Invoker("startAttack")
	boolean abyssalmacros$startAttack();

	@Invoker("startUseItem")
	void abyssalmacros$startUseItem();

	@Accessor("rightClickDelay")
	int abyssalmacros$getRightClickDelay();
}
