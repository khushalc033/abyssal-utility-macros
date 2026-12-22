package com.abyssalmacros.setting;

import com.google.gson.JsonElement;
import java.util.List;
import java.util.function.BooleanSupplier;

public abstract class Setting<T> {
	private final String name;
	private final T defaultValue;
	private T value;
	private BooleanSupplier visibility = () -> true;

	protected Setting(String name, T defaultValue) {
		this.name = name;
		this.defaultValue = defaultValue;
		this.value = defaultValue;
	}

	public final String name() {
		return name;
	}

	public final T get() {
		return value;
	}

	public void set(T value) {
		this.value = value;
	}

	public final void reset() {
		value = defaultValue;
	}

	public final boolean visible() {
		return visibility.getAsBoolean();
	}

	public final Setting<T> visibleWhen(BooleanSupplier condition) {
		visibility = condition;
		return this;
	}

	public abstract String format();

	public abstract String hint();

	public abstract boolean parse(String input);

	public abstract JsonElement toJson();

	public abstract void fromJson(JsonElement json);

	public List<String> suggestions() {
		return List.of();
	}
}
