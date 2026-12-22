package com.abyssalmacros.setting;

import com.abyssalmacros.util.Names;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class EnumSetting<E extends Enum<E>> extends Setting<E> {
	private final E[] constants;

	public EnumSetting(String name, E defaultValue) {
		super(name, defaultValue);
		this.constants = defaultValue.getDeclaringClass().getEnumConstants();
	}

	public void cycle(int step) {
		set(constants[Math.floorMod(get().ordinal() + step, constants.length)]);
	}

	@Override
	public String format() {
		return Names.title(get().name());
	}

	@Override
	public String hint() {
		return String.join("/", suggestions());
	}

	@Override
	public boolean parse(String input) {
		String wanted = Names.normalize(input);
		for (E constant : constants) {
			if (Names.normalize(constant.name()).equals(wanted)) {
				set(constant);
				return true;
			}
		}
		return false;
	}

	@Override
	public JsonElement toJson() {
		return new JsonPrimitive(get().name());
	}

	@Override
	public void fromJson(JsonElement json) {
		if (!json.isJsonPrimitive()) return;
		for (E constant : constants) {
			if (constant.name().equalsIgnoreCase(json.getAsString())) set(constant);
		}
	}

	@Override
	public List<String> suggestions() {
		return Arrays.stream(constants).map(constant -> Names.title(constant.name())).collect(Collectors.toList());
	}
}
