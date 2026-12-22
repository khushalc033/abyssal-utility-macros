package com.abyssalmacros.setting;

import com.abyssalmacros.util.Keys;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Optional;

public final class KeybindSetting extends Setting<Integer> {
	public KeybindSetting(String name, int defaultKey) {
		super(name, defaultKey);
	}

	@Override
	public String format() {
		return Keys.label(get());
	}

	@Override
	public String hint() {
		return "key name or none";
	}

	@Override
	public boolean parse(String input) {
		Optional<Integer> key = Keys.parse(input);
		key.ifPresent(this::set);
		return key.isPresent();
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(Keys.serialize(get()));
	}

	@Override
	public void fromJson(JsonElement json) {
		if (json.isJsonPrimitive()) Keys.parse(json.getAsString()).ifPresent(this::set);
	}
}
