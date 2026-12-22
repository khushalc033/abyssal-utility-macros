package com.abyssalmacros.module;

import com.abyssalmacros.setting.Setting;
import com.abyssalmacros.util.Keys;
import com.abyssalmacros.util.Names;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public abstract class Module {
	private final String name;
	private final String description;
	private final Category category;
	private final List<Setting<?>> settings = new ArrayList<>();
	private boolean enabled;
	private boolean favourite;
	private int key = Keys.NONE;
	private boolean keyHeld;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	protected final void register(Setting<?>... settings) {
		this.settings.addAll(Arrays.asList(settings));
	}

	public final String name() {
		return name;
	}

	public final String id() {
		return Names.normalize(name);
	}

	public final String description() {
		return description;
	}

	public final Category category() {
		return category;
	}

	public final Category displayCategory() {
		return favourite ? Category.FAVOURITES : category;
	}

	public final boolean isFavourite() {
		return favourite;
	}

	public final void setFavourite(boolean favourite) {
		this.favourite = favourite;
	}

	public final List<Setting<?>> settings() {
		return Collections.unmodifiableList(settings);
	}

	public final Optional<Setting<?>> setting(String query) {
		String id = Names.normalize(query);
		return settings.stream().filter(setting -> Names.normalize(setting.name()).equals(id)).findFirst();
	}

	public final boolean isEnabled() {
		return enabled;
	}

	public final void setEnabled(boolean enabled) {
		if (this.enabled == enabled) return;
		this.enabled = enabled;
		if (enabled) onEnable();
		else onDisable();
	}

	public final void toggle() {
		setEnabled(!enabled);
	}

	public final int key() {
		return key;
	}

	public final void setKey(int key) {
		this.key = key;
	}

	public final void updateBind(boolean down) {
		if (down && !keyHeld && key != Keys.NONE) toggle();
		keyHeld = down;
	}

	public boolean enabledByDefault() {
		return false;
	}

	public boolean rememberEnabled() {
		return true;
	}

	public void init() {
	}

	public void onTick() {
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}
}
