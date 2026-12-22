package com.abyssalmacros.config;

import com.abyssalmacros.AbyssalMacrosClient;
import com.abyssalmacros.Modules;
import com.abyssalmacros.module.Module;
import com.abyssalmacros.setting.Setting;
import com.abyssalmacros.ui.Theme;
import com.abyssalmacros.util.Keys;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class ConfigManager {
	private static final Path DIR = FabricLoader.getInstance().getConfigDir().resolve("abyssalmacros");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Pattern PROFILE_NAME = Pattern.compile("[A-Za-z0-9_-]{1,32}");
	private static final String STATE = "gui-state";
	private static Ui ui = new Ui();

	private ConfigManager() {
	}

	public static void init() {
		ui = read(file(STATE), Ui.class).orElseGet(Ui::new);
		if (ui.theme == null) ui.theme = Theme.BLUE_OCEAN;
		apply(ui.profile);
	}

	public static Ui ui() {
		return ui;
	}

	public static String active() {
		return ui.profile;
	}

	public static boolean isValidName(String profile) {
		return PROFILE_NAME.matcher(profile).matches() && !profile.equals(STATE);
	}

	public static List<String> profiles() {
		try (Stream<Path> files = Files.list(DIR)) {
			return files.map(path -> path.getFileName().toString())
				.filter(name -> name.endsWith(".json") && !name.equals(STATE + ".json"))
				.map(name -> name.substring(0, name.length() - ".json".length()))
				.sorted()
				.toList();
		} catch (IOException e) {
			return List.of();
		}
	}

	public static boolean load(String profile) {
		if (!Files.isRegularFile(file(profile))) return false;
		apply(profile);
		saveState();
		return true;
	}

	public static void save(String profile) {
		Profile snapshot = new Profile();
		for (Module module : Modules.all()) {
			Entry entry = new Entry();
			entry.enabled = module.rememberEnabled() && module.isEnabled();
			entry.favourite = module.isFavourite();
			entry.bind = Keys.serialize(module.key());
			for (Setting<?> setting : module.settings()) entry.settings.put(setting.name(), setting.toJson());
			snapshot.modules.put(module.name(), entry);
		}
		write(file(profile), snapshot);
		ui.profile = profile;
		saveState();
	}

	public static void reset(String profile) {
		for (Module module : Modules.all()) {
			module.setEnabled(false);
			module.setKey(Keys.NONE);
			module.setFavourite(false);
			module.settings().forEach(Setting::reset);
			module.setEnabled(module.enabledByDefault());
		}
		save(profile);
	}

	public static void saveState() {
		write(file(STATE), ui);
	}

	public static void saveActive() {
		save(ui.profile);
	}

	private static void apply(String profile) {
		Profile loaded = read(file(profile), Profile.class).orElse(null);
		for (Module module : Modules.all()) {
			Entry entry = loaded == null ? null : loaded.modules.get(module.name());
			applyModule(module, entry);
		}
		ui.profile = profile;
	}

	private static void applyModule(Module module, Entry entry) {
		module.setEnabled(false);
		module.setFavourite(entry != null && entry.favourite);
		module.settings().forEach(Setting::reset);
		if (entry == null) {
			module.setKey(Keys.NONE);
			module.setEnabled(module.enabledByDefault());
			return;
		}
		module.setKey(Keys.parse(entry.bind).orElse(Keys.NONE));
		for (Setting<?> setting : module.settings()) {
			JsonElement json = entry.settings.get(setting.name());
			if (json != null) setting.fromJson(json);
		}
		module.setEnabled(module.rememberEnabled() && entry.enabled);
	}

	private static Path file(String name) {
		return DIR.resolve(name + ".json");
	}

	private static <T> Optional<T> read(Path file, Class<T> type) {
		if (!Files.isRegularFile(file)) return Optional.empty();
		try (Reader reader = Files.newBufferedReader(file)) {
			return Optional.ofNullable(GSON.fromJson(reader, type));
		} catch (IOException | JsonParseException e) {
			AbyssalMacrosClient.LOGGER.warn("Could not read {}, using defaults", file, e);
			return Optional.empty();
		}
	}

	private static void write(Path file, Object value) {
		try {
			Files.createDirectories(DIR);
			Files.writeString(file, GSON.toJson(value));
		} catch (IOException e) {
			AbyssalMacrosClient.LOGGER.error("Could not write {}", file, e);
		}
	}

	public static final class Ui {
		public String profile = "default";
		public Theme theme = Theme.BLUE_OCEAN;
		public Map<String, Position> windows = new LinkedHashMap<>();
		public Position hud;
	}

	public static final class Position {
		public int x;
		public int y;
		public boolean collapsed;
		public boolean manual;

		public Position() {
		}

		public Position(int x, int y) {
			this.x = x;
			this.y = y;
		}
	}

	private static final class Profile {
		Map<String, Entry> modules = new LinkedHashMap<>();
	}

	private static final class Entry {
		boolean enabled;
		boolean favourite;
		String bind = "";
		Map<String, JsonElement> settings = new LinkedHashMap<>();
	}
}
