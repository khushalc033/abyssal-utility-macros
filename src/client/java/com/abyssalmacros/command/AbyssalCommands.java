package com.abyssalmacros.command;

import com.abyssalmacros.Modules;
import com.abyssalmacros.config.ConfigManager;
import com.abyssalmacros.module.Module;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;

public final class AbyssalCommands {
	private static final SuggestionProvider<FabricClientCommandSource> SUGGESTIONS = AbyssalCommands::suggest;

	private AbyssalCommands() {
	}

	public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext registries) {
		dispatcher.register(ClientCommands.literal("abyssal")
			.executes(context -> run(context, "help"))
			.then(ClientCommands.argument("command", StringArgumentType.greedyString())
				.suggests(SUGGESTIONS)
				.executes(context -> run(context, StringArgumentType.getString(context, "command")))));
	}

	private static int run(CommandContext<FabricClientCommandSource> context, String line) {
		Commands.run(line, context.getSource()::sendFeedback);
		return 1;
	}

	private static CompletableFuture<Suggestions> suggest(CommandContext<FabricClientCommandSource> context, SuggestionsBuilder builder) {
		String text = builder.getRemaining();
		int space = text.indexOf(' ');
		if (space < 0) return SharedSuggestionProvider.suggest(Commands.SUBCOMMANDS, builder);
		SuggestionsBuilder argument = builder.createOffset(builder.getStart() + space + 1);
		return switch (text.substring(0, space).toLowerCase(Locale.ROOT)) {
			case "toggle", "bind", "set" -> SharedSuggestionProvider.suggest(Modules.all().stream().map(Module::name), argument);
			case "config" -> SharedSuggestionProvider.suggest(ConfigManager.profiles(), argument);
			default -> builder.buildFuture();
		};
	}
}
