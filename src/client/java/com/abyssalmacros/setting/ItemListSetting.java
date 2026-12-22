package com.abyssalmacros.setting;

import com.abyssalmacros.util.Names;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public final class ItemListSetting extends Setting<Set<String>> {
	private final Supplier<List<String>> options;

	public ItemListSetting(String name, List<String> options, Set<String> defaults) {
		super(name, Set.copyOf(defaults));
		List<String> fixed = List.copyOf(options);
		this.options = () -> fixed;
	}

	public ItemListSetting(String name, Supplier<List<String>> options) {
		super(name, Set.of());
		this.options = options;
	}

	public List<String> options() {
		return options.get();
	}

	public boolean contains(String id) {
		return get().contains(id);
	}

	public void toggle(String id) {
		Set<String> next = new LinkedHashSet<>(get());
		if (!next.remove(id)) next.add(id);
		set(next);
	}

	@Override
	public void set(Set<String> value) {
		super.set(Collections.unmodifiableSet(new LinkedHashSet<>(value)));
	}

	public static String shortName(String id) {
		return id.substring(id.indexOf(':') + 1);
	}

	@Override
	public String format() {
		return get().isEmpty() ? "None" : get().size() + " selected";
	}

	@Override
	public String hint() {
		return "comma-separated: " + suggestions().stream().collect(Collectors.joining(", "));
	}

	@Override
	public boolean parse(String input) {
		if (input.isBlank() || Names.normalize(input).equals("none")) {
			set(Set.of());
			return true;
		}
		Set<String> picked = new LinkedHashSet<>();
		for (String token : input.split(",")) {
			Optional<String> match = findOption(token);
			if (match.isEmpty()) return false;
			picked.add(match.get());
		}
		set(picked);
		return true;
	}

	private Optional<String> findOption(String token) {
		String wanted = Names.normalize(token);
		return options().stream().filter(option -> option.equalsIgnoreCase(token.trim())
			|| (option.startsWith("minecraft:") && Names.normalize(shortName(option)).equals(wanted))
			|| (!option.contains(":") && Names.normalize(option).equals(wanted))).findFirst();
	}

	@Override
	public JsonElement toJson() {
		JsonArray array = new JsonArray();
		get().forEach(array::add);
		return array;
	}

	@Override
	public void fromJson(JsonElement json) {
		if (!json.isJsonArray()) return;
		Set<String> loaded = new LinkedHashSet<>();
		json.getAsJsonArray().forEach(element -> loaded.add(element.getAsString()));
		set(loaded);
	}

	@Override
	public List<String> suggestions() {
		return options().stream().map(id -> id.startsWith("minecraft:") ? shortName(id) : id).toList();
	}
}
