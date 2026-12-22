package com.abyssalmacros.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Locale;

public final class DoubleSetting extends Setting<Double> {
	private final double min;
	private final double max;
	private final double step;

	public DoubleSetting(String name, double defaultValue, double min, double max, double step) {
		super(name, defaultValue);
		this.min = min;
		this.max = max;
		this.step = step;
	}

	public double min() {
		return min;
	}

	public double max() {
		return max;
	}

	@Override
	public void set(Double value) {
		double clamped = Math.clamp(value, min, max);
		super.set(Math.round((clamped - min) / step) * step + min);
	}

	@Override
	public String format() {
		return String.format(Locale.ROOT, "%.2f", get());
	}

	@Override
	public String hint() {
		return min + "-" + max;
	}

	@Override
	public boolean parse(String input) {
		try {
			double value = Double.parseDouble(input.trim());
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
		if (json.isJsonPrimitive()) set(json.getAsDouble());
	}
}
