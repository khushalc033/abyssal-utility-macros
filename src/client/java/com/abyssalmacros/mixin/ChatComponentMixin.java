package com.abyssalmacros.mixin;

import com.abyssalmacros.Modules;
import com.abyssalmacros.modules.safety.BetterChat;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
	@ModifyVariable(method = "addMessage", at = @At("HEAD"), argsOnly = true)
	private Component abyssalmacros$decorate(Component message) {
		return Modules.get(BetterChat.class).decorate(message);
	}

	@ModifyConstant(method = {"addMessageToDisplayQueue", "addMessageToQueue"}, constant = @Constant(intValue = 100), require = 2)
	private int abyssalmacros$history(int limit) {
		return Modules.get(BetterChat.class).historyLimit(limit);
	}
}
