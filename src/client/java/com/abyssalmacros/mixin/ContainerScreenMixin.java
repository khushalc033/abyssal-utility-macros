package com.abyssalmacros.mixin;

import com.abyssalmacros.Modules;
import com.abyssalmacros.modules.automation.InventoryTweaks;
import com.abyssalmacros.modules.visual.ContainerPreview;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenMixin {
	@Shadow @Final protected AbstractContainerMenu menu;
	@Shadow protected Slot hoveredSlot;
	@Shadow protected abstract Slot getHoveredSlot(double x, double y);
	@Shadow protected abstract void slotClicked(Slot slot, int index, int button, ContainerInput action);
	@Unique private Slot abyssalmacros$last;
	@Unique private Slot abyssalmacros$start;

	@Inject(method = "extractTooltip", at = @At("HEAD"), cancellable = true)
	private void abyssalmacros$preview(GuiGraphicsExtractor graphics, int x, int y, CallbackInfo ci) {
		if (hoveredSlot != null && menu.getCarried().isEmpty()
			&& Modules.get(ContainerPreview.class).draw(graphics, hoveredSlot.getItem(), x, y)) ci.cancel();
	}

	@Inject(method = "mouseClicked", at = @At("HEAD"))
	private void abyssalmacros$startDrag(MouseButtonEvent event, boolean twice, CallbackInfoReturnable<Boolean> cir) {
		abyssalmacros$start = abyssalmacros$last = null;
		if (event.button() != 0 || !event.hasShiftDown() || !Modules.get(InventoryTweaks.class).dragEnabled()) return;
		Slot slot = getHoveredSlot(event.x(), event.y());
		if (abyssalmacros$movable(slot)) abyssalmacros$start = abyssalmacros$last = slot;
	}

	@Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
	private void abyssalmacros$drag(MouseButtonEvent event, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
		if (abyssalmacros$start == null || !event.hasShiftDown() || event.button() != 0) return;
		// Fast mouse events can cross several chest slots in one frame.
		int steps = Math.clamp((int) Math.ceil(Math.hypot(dx, dy) / 6), 1, 128);
		for (int i = steps - 1; i >= 0; i--) {
			Slot slot = getHoveredSlot(event.x() - dx * i / steps, event.y() - dy * i / steps);
			if (slot == null || slot == abyssalmacros$last || slot.container != abyssalmacros$start.container) continue;
			abyssalmacros$last = slot;
			if (abyssalmacros$movable(slot)) slotClicked(slot, slot.index, 0, ContainerInput.QUICK_MOVE);
		}
		cir.setReturnValue(true);
	}

	@Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
	private void abyssalmacros$wheel(double x, double y, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
		if (dy == 0 || !Modules.get(InventoryTweaks.class).wheelEnabled()) return;
		var window = Minecraft.getInstance().getWindow();
		if (!InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT) && !InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT)) return;
		Slot slot = getHoveredSlot(x, y);
		if (!abyssalmacros$movable(slot)) return;
		slotClicked(slot, slot.index, 0, ContainerInput.QUICK_MOVE);
		cir.setReturnValue(true);
	}

	@Unique
	private boolean abyssalmacros$movable(Slot slot) {
		return !((Object) this instanceof CreativeModeInventoryScreen) && slot != null && slot.hasItem()
			&& slot.isActive() && menu.getCarried().isEmpty() && slot.mayPickup(Minecraft.getInstance().player);
	}
}
