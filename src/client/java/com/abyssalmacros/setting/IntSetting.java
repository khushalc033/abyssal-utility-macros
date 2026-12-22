package com.abyssalmacros.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class IntSetting extends Setting<Integer> {
	private final int min;
	private final int max;

	public IntSetting(String name, int defaultValue, int min, int max) {
		super(name, defaultValue);
		this.min = min;
		this.max = max;
	}

	public int min() {
		return min;
	}

	public int max() {
		return max;
	}

	@Override
	public void set(Integer value) {
		super.set(Math.clamp(value, min, max));
	}

	@Override
	public String format() {
		return String.valueOf(get());
	}

	@Override
	public String hint() {
		return min + "-" + max;
	}

	@Override
	public boolean parse(String input) {
		try {
			int value = Integer.parseInt(input.trim());
			if (value < min || value > max) return false;
			set(value);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get());
	}

	@Override
	public void fromJson(JsonElement json) {
		if (json.isJsonPrimitive()) set(json.getAsInt());
	}
}
