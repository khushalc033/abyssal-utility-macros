package com.abyssalmacros.module;

public enum Category {
	FAVOURITES("Favourites"),
	FARMING("Farming"),
	AUTOMATION("Tools & Inventory"),
	PLAYER("Player & Safety"),
	VISUALS("Visuals & Chat");

	private final String displayName;

	Category(String displayName) {
		this.displayName = displayName;
	}

	public String displayName() {
		return displayName;
	}
}
