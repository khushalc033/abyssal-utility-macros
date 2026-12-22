package com.abyssalmacros.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.List;
import java.util.Locale;

public final class BoolSetting extends Setting<Boolean> {
	public BoolSetting(String name, boolean defaultValue) {
		super(name, defaultValue);
	}

	public void toggle() {
		set(!get());
	}

	@Override
	public String format() {
		return get() ? "On" : "Off";
	}

	@Override
	public String hint() {
		return "on/off";
	}

	@Override
	public boolean parse(String input) {
		Boolean parsed = switch (input.trim().toLowerCase(Locale.ROOT)) {
			case "on", "true", "yes", "1" -> true;
			case "off", "false", "no", "0" -> false;
			default -> null;
		};
		if (parsed != null) set(parsed);
		return parsed != null;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	public void fromJson(JsonElement json) {
		if (json.isJsonPrimitive()) set(json.getAsBoolean());
	}

	@Override
	public List<String> suggestions() {
		return List.of("on", "off");
	}
}
