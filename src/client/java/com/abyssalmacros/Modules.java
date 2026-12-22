package com.abyssalmacros;

import com.abyssalmacros.hud.ActiveModulesHud;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.modules.automation.AutoClicker;
import com.abyssalmacros.modules.automation.AutoRefill;
import com.abyssalmacros.modules.automation.AutoTool;
import com.abyssalmacros.modules.automation.InventoryTweaks;
import com.abyssalmacros.modules.farming.AutoBonemeal;
import com.abyssalmacros.modules.farming.AutoBreed;
import com.abyssalmacros.modules.farming.AutoFish;
import com.abyssalmacros.modules.farming.AutoMobKiller;
import com.abyssalmacros.modules.farming.AutoReplant;
import com.abyssalmacros.modules.player.AutoEat;
import com.abyssalmacros.modules.player.Sneak;
import com.abyssalmacros.modules.player.Sprint;
import com.abyssalmacros.modules.safety.AutoReconnect;
import com.abyssalmacros.modules.safety.BetterChat;
import com.abyssalmacros.modules.visual.BetterTab;
import com.abyssalmacros.modules.visual.ContainerPreview;
import com.abyssalmacros.modules.visual.Freecam;
import com.abyssalmacros.modules.visual.Fullbright;
import com.abyssalmacros.util.Keys;
import com.abyssalmacros.util.Names;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;

public final class Modules {
	private static List<Module> all = List.of();

	private Modules() {
	}

	public static void init() {
		all = List.of(
			new Freecam(), new AutoFish(), new AutoReplant(), new AutoBonemeal(), new AutoBreed(),
			new AutoClicker(), new AutoTool(), new AutoRefill(), new InventoryTweaks(),
			new AutoEat(), new AutoMobKiller(), new Sprint(), new Sneak(),
			new AutoReconnect(), new BetterChat(),
			new Fullbright(), new BetterTab(), new ContainerPreview(), new ActiveModulesHud()
		);
		all.forEach(Module::init);
	}

	public static List<Module> all() {
		return all;
	}

	public static <T extends Module> T get(Class<T> type) {
		return type.cast(all.stream().filter(type::isInstance).findFirst().orElseThrow());
	}

	public static Optional<Module> find(String query) {
		String id = Names.normalize(query);
		return all.stream().filter(module -> module.id().equals(id)).findFirst();
	}

	public static void tick(Minecraft mc) {
		boolean screenOpen = mc.gui.screen() != null;
		for (Module module : all) {
			module.updateBind(!screenOpen && module.key() != Keys.NONE && InputConstants.isKeyDown(mc.getWindow(), module.key()));
		}
		Freecam camera = get(Freecam.class);
		for (Module module : all) {
			if (!module.isEnabled()) continue;
			if (camera.isEnabled() && (module.category() == Category.FARMING || module.category() == Category.AUTOMATION
				|| module instanceof AutoEat || module instanceof Sneak)) {
				if (module instanceof AutoMobKiller) module.setEnabled(false);
				if (module instanceof AutoClicker clicker) clicker.pause();
				continue;
			}
			module.onTick();
		}
	}

	public static int disableAll() {
		long enabled = all.stream().filter(Module::isEnabled).count();
		all.forEach(module -> module.setEnabled(false));
		return (int) enabled;
	}
}
