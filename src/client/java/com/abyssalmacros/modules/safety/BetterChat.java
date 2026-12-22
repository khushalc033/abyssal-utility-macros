package com.abyssalmacros.modules.safety;

import com.abyssalmacros.command.Chat;
import com.abyssalmacros.module.Category;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.BoolSetting;
import com.abyssalmacros.setting.IntSetting;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public final class BetterChat extends Module {
	private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("'['HH:mm'] '");
	private static final String NUMBER = "[-+]?\\d+(?:\\.\\d+)?";
	private static final String GAP = "(?:\\s*[,/]\\s*|\\s+)";
	private static final Pattern COORDINATES = Pattern.compile("(?i)(?<![\\w.])(?:"
		+ NUMBER + GAP + NUMBER + GAP + NUMBER
		+ "|x\\s*[:=]?\\s*" + NUMBER + GAP + "(?:y\\s*[:=]?\\s*" + NUMBER + GAP + ")?z\\s*[:=]?\\s*" + NUMBER
		+ ")(?!\\w)");
	private final BoolSetting timestamps = new BoolSetting("Timestamps", true);
	private final BoolSetting mentions = new BoolSetting("Mention Marker", true);
	private final BoolSetting protect = new BoolSetting("Protect Coords", true);
	private final IntSetting history = new IntSetting("History Lines", 300, 100, 1000);

	public BetterChat() {
		super("Better Chat", "Local timestamps, mentions, longer history and a coordinate warning.", Category.VISUALS);
		register(timestamps, mentions, protect, history);
	}

	public boolean allowChat(String text) {
		if (!isEnabled() || !protect.get() || !looksLikeCoordinates(text)) return true;
		Chat.local(Chat.error("Not sent: possible coordinates. Edit the message or turn off Better Chat > Protect Coords."));
		return false;
	}

	static boolean looksLikeCoordinates(String text) {
		return COORDINATES.matcher(text).find();
	}

	public int historyLimit(int vanilla) {
		return isEnabled() ? history.get() : vanilla;
	}

	public Component decorate(Component message) {
		if (!isEnabled()) return message;
		var prefix = Component.empty();
		if (timestamps.get()) prefix.append(Component.literal(CLOCK.format(LocalTime.now())).withStyle(ChatFormatting.GRAY));
		var player = Minecraft.getInstance().player;
		if (mentions.get() && player != null && Pattern.compile("(?i)\\b" + Pattern.quote(player.getGameProfile().name()) + "\\b")
			.matcher(message.getString()).find()) {
			prefix.append(Component.literal("@ ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
		}
		return prefix.append(message);
	}
}
