package com.abyssalmacros.setting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.abyssalmacros.util.Names;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SettingsTest {
	enum Mode {
		BOTH,
		BOBBER_MOTION,
		SPLASH_SOUND
	}

	@Test
	void boolAcceptsCommonWordsAndRejectsOthers() {
		BoolSetting setting = new BoolSetting("Flag", false);
		assertTrue(setting.parse("on"));
		assertTrue(setting.get());
		assertTrue(setting.parse("NO") && !setting.get());
		assertFalse(setting.parse("maybe"));
	}

	@Test
	void intClampsOnSetAndRejectsOutOfRangeText() {
		IntSetting setting = new IntSetting("Reel Delay", 4, 0, 40);
		setting.set(99);
		assertEquals(40, setting.get());
		assertFalse(setting.parse("41"));
		assertFalse(setting.parse("abc"));
		assertTrue(setting.parse("12"));
		assertEquals(12, setting.get());
	}

	@Test
	void doubleSnapsToStep() {
		DoubleSetting setting = new DoubleSetting("Scale", 1.0, 0.5, 2.0, 0.05);
		setting.set(1.27);
		assertEquals(1.25, setting.get(), 1e-9);
		assertFalse(setting.parse("3"));
	}

	@Test
	void enumParsesLooselyAndCyclesWithWrap() {
		EnumSetting<Mode> setting = new EnumSetting<>("Detection Mode", Mode.BOTH);
		assertTrue(setting.parse("bobber motion"));
		assertEquals(Mode.BOBBER_MOTION, setting.get());
		assertTrue(setting.parse("Splash-Sound"));
		setting.cycle(1);
		assertEquals(Mode.BOTH, setting.get());
		setting.cycle(-1);
		assertEquals(Mode.SPLASH_SOUND, setting.get());
	}

	@Test
	void stringTrimsAndRespectsMaxLength() {
		StringSetting setting = new StringSetting("Title", "x", 5);
		assertTrue(setting.parse("  Hello World  "));
		assertEquals("Hello", setting.get());
		assertFalse(setting.parse("   "));
	}

	@Test
	void itemListParsesShortNamesAndNone() {
		ItemListSetting setting = new ItemListSetting("Crops", List.of("minecraft:wheat_seeds", "minecraft:carrot"), Set.of("minecraft:carrot"));
		assertTrue(setting.parse("wheat seeds, carrot"));
		assertTrue(setting.contains("minecraft:wheat_seeds") && setting.contains("minecraft:carrot"));
		assertTrue(setting.parse("none"));
		assertTrue(setting.get().isEmpty());
		assertFalse(setting.parse("apple"));
		setting.toggle("minecraft:carrot");
		assertTrue(setting.contains("minecraft:carrot"));
	}

	@Test
	void jsonRoundTripKeepsEveryValueType() {
		BoolSetting bool = new BoolSetting("Flag", false);
		bool.set(true);
		IntSetting integer = new IntSetting("Count", 1, 0, 10);
		integer.set(7);
		EnumSetting<Mode> choice = new EnumSetting<>("Mode", Mode.BOTH);
		choice.set(Mode.SPLASH_SOUND);
		StringSetting text = new StringSetting("Title", "a", 32);
		text.set("Hud");
		ItemListSetting list = new ItemListSetting("Items", List.of("minecraft:bone_meal"), Set.of());
		list.toggle("minecraft:bone_meal");

		BoolSetting boolCopy = new BoolSetting("Flag", false);
		IntSetting intCopy = new IntSetting("Count", 1, 0, 10);
		EnumSetting<Mode> enumCopy = new EnumSetting<>("Mode", Mode.BOTH);
		StringSetting textCopy = new StringSetting("Title", "a", 32);
		ItemListSetting listCopy = new ItemListSetting("Items", List.of("minecraft:bone_meal"), Set.of());
		boolCopy.fromJson(bool.toJson());
		intCopy.fromJson(integer.toJson());
		enumCopy.fromJson(choice.toJson());
		textCopy.fromJson(text.toJson());
		listCopy.fromJson(list.toJson());

		assertEquals(true, boolCopy.get());
		assertEquals(7, intCopy.get());
		assertEquals(Mode.SPLASH_SOUND, enumCopy.get());
		assertEquals("Hud", textCopy.get());
		assertEquals(Set.of("minecraft:bone_meal"), listCopy.get());
	}

	@Test
	void visibilityFollowsItsCondition() {
		BoolSetting gate = new BoolSetting("Gate", false);
		IntSetting dependent = new IntSetting("Dependent", 1, 0, 5);
		dependent.visibleWhen(gate::get);
		assertFalse(dependent.visible());
		gate.toggle();
		assertTrue(dependent.visible());
	}

	@Test
	void namesNormalizeAndTitleCase() {
		assertEquals("autofishdetection", Names.normalize("Auto-Fish Detection"));
		assertEquals("Silk Touch", Names.title("SILK_TOUCH"));
	}
}
