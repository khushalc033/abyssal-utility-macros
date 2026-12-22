package com.abyssalmacros.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class StringSetting extends Setting<String> {
	private final int maxLength;

	public StringSetting(String name, String defaultValue, int maxLength) {
		super(name, defaultValue);
		this.maxLength = maxLength;
	}

	public int maxLength() {
		return maxLength;
	}

	@Override
	public void set(String value) {
		super.set(value.length() > maxLength ? value.substring(0, maxLength) : value);
	}

	@Override
	public String format() {
		return get();
	}

	@Override
	public String hint() {
		return "text, up to " + maxLength + " characters";
	}

	@Override
	public boolean parse(String input) {
		if (input.isBlank()) return false;
		set(input.trim());
		return true;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	public void fromJson(JsonElement json) {
		if (json.isJsonPrimitive()) set(json.getAsString());
	}
}
