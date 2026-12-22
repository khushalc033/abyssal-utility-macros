package com.abyssalmacros.command;

import com.abyssalmacros.Modules;
import com.abyssalmacros.config.ConfigManager;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.Setting;
import com.abyssalmacros.util.Keys;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class Commands {
	public static final List<String> SUBCOMMANDS = List.of("toggle", "bind", "set", "modules", "config", "panic", "help");
	private static final List<String> USAGE = List.of(
		".toggle <module>",
		".bind <module> <key|none>",
		".set <module> <setting> <value>",
		".modules",
		".config <save|load|reset|list> [profile]",
		".panic",
		".help"
	);

	private record Target(Module module, List<String> rest) {
	}

	private Commands() {
	}

	public static boolean isChatCommand(String message) {
		return message.length() > 1 && message.charAt(0) == '.' && Character.isLetter(message.charAt(1));
	}

	public static void run(String line, Consumer<Component> out) {
		List<String> args = List.of(line.trim().split("\\s+"));
		String command = args.getFirst().toLowerCase(Locale.ROOT);
		List<String> rest = args.subList(1, args.size());
		switch (command) {
			case "help" -> help(out);
			case "modules" -> modules(out);
			case "panic" -> panic(out);
			case "toggle" -> toggle(String.join(" ", rest), out);
			case "bind" -> bind(rest, out);
			case "set" -> set(rest, out);
			case "config" -> config(rest, out);
			default -> out.accept(Chat.error("Unknown command '" + command + "'. Try .help"));
		}
	}

	private static void help(Consumer<Component> out) {
		out.accept(Chat.info("Commands (also available as /abyssal <command>):"));
		USAGE.forEach(line -> out.accept(Component.literal("  " + line).withStyle(ChatFormatting.GRAY)));
	}

	private static void modules(Consumer<Component> out) {
		out.accept(Chat.info("Modules (green = enabled):"));
		for (Category category : Category.values()) {
			MutableComponent line = Component.literal("  " + category.displayName() + ": ").withStyle(ChatFormatting.GOLD);
			List<Module> modules = Modules.all().stream().filter(module -> module.displayCategory() == category).toList();
			if (modules.isEmpty()) continue;
			for (int i = 0; i < modules.size(); i++) {
				Module module = modules.get(i);
				line.append(Component.literal(module.name()).withStyle(module.isEnabled() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
				if (i < modules.size() - 1) line.append(Component.literal(", ").withStyle(ChatFormatting.DARK_GRAY));
			}
			out.accept(line);
		}
	}

	private static void toggle(String moduleName, Consumer<Component> out) {
		findModule(moduleName, out).ifPresent(module -> {
			module.toggle();
			ConfigManager.saveActive();
			out.accept(Chat.info(module.name() + (module.isEnabled() ? " enabled." : " disabled.")));
		});
	}

	private static void bind(List<String> args, Consumer<Component> out) {
		Optional<Target> target = findTarget(args, out);
		if (target.isEmpty()) return;
		String keyName = String.join(" ", target.get().rest());
		Optional<Integer> key = Keys.parse(keyName);
		if (key.isEmpty()) {
			out.accept(Chat.error("Unknown key '" + keyName + "'. Use a key name like R, F5 or right shift, or none."));
			return;
		}
		Module module = target.get().module();
		module.setKey(key.get());
		ConfigManager.saveActive();
		out.accept(Chat.info(key.get() == Keys.NONE ? "Cleared the bind for " + module.name() + "." : module.name() + " bound to " + Keys.label(key.get()) + "."));
	}

	private static void set(List<String> args, Consumer<Component> out) {
		Optional<Target> target = findTarget(args, out);
		if (target.isEmpty()) return;
		Module module = target.get().module();
		List<String> tokens = target.get().rest();
		for (int split = 1; split < tokens.size(); split++) {
			Optional<Setting<?>> setting = module.setting(String.join(" ", tokens.subList(0, split)));
			if (setting.isPresent()) {
				applySetting(module, setting.get(), String.join(" ", tokens.subList(split, tokens.size())), out);
				return;
			}
		}
		out.accept(Chat.error("Usage: .set <module> <setting> <value>. " + module.name() + " has no setting called '" + String.join(" ", tokens) + "'."));
	}

	private static void applySetting(Module module, Setting<?> setting, String value, Consumer<Component> out) {
		if (!setting.parse(value)) {
			out.accept(Chat.error("Invalid value '" + value + "' for " + setting.name() + ". Expected " + setting.hint() + "."));
			return;
		}
		ConfigManager.saveActive();
		out.accept(Chat.info(module.name() + " " + setting.name() + " set to " + setting.format() + "."));
	}

	private static void panic(Consumer<Component> out) {
		int disabled = Modules.disableAll();
		ConfigManager.saveActive();
		out.accept(Chat.info("Panic: disabled " + disabled + " module" + (disabled == 1 ? "" : "s") + "."));
	}

	private static void config(List<String> args, Consumer<Component> out) {
		String action = args.isEmpty() ? "" : args.getFirst().toLowerCase(Locale.ROOT);
		String profile = args.size() > 1 ? args.get(1) : ConfigManager.active();
		if (action.equals("list")) {
			List<String> profiles = ConfigManager.profiles();
			out.accept(Chat.info("Profiles: " + (profiles.isEmpty() ? "none saved yet" : String.join(", ", profiles))));
			return;
		}
		if (!List.of("save", "load", "reset").contains(action)) {
			out.accept(Chat.error("Usage: .config <save|load|reset|list> [profile]"));
			return;
		}
		if (!ConfigManager.isValidName(profile)) {
			out.accept(Chat.error("Profile names use letters, digits, '-' or '_' (max 32)."));
			return;
		}
		switch (action) {
			case "save" -> {
				ConfigManager.save(profile);
				out.accept(Chat.info("Saved profile '" + profile + "'."));
			}
			case "load" -> out.accept(ConfigManager.load(profile)
				? Chat.info("Loaded profile '" + profile + "'.")
				: Chat.error("No saved profile called '" + profile + "'."));
			default -> {
				ConfigManager.reset(profile);
				out.accept(Chat.info("Reset profile '" + profile + "' to defaults."));
			}
		}
	}

	private static Optional<Module> findModule(String name, Consumer<Component> out) {
		if (name.isBlank()) {
			out.accept(Chat.error("Name a module. Use .modules to list them."));
			return Optional.empty();
		}
		Optional<Module> module = Modules.find(name);
		if (module.isEmpty()) out.accept(Chat.error("Unknown module '" + name + "'. Use .modules to list them."));
		return module;
	}

	private static Optional<Target> findTarget(List<String> tokens, Consumer<Component> out) {
		for (int end = tokens.size(); end > 0; end--) {
			Optional<Module> module = Modules.find(String.join(" ", tokens.subList(0, end)));
			if (module.isPresent()) return Optional.of(new Target(module.get(), tokens.subList(end, tokens.size())));
		}
		findModule(tokens.isEmpty() ? "" : tokens.getFirst(), out);
		return Optional.empty();
	}
}
