/*
 * MCreator (https://mcreator.net/)
 * Copyright (C) 2020 Pylo and contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package net.mcreator.unit.plugin;

import com.google.gson.Gson;
import net.mcreator.Launcher;
import net.mcreator.plugin.Plugin;
import net.mcreator.util.MCreatorVersionNumber;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class PluginSupportedVersionsTest {

	private static void setMCreatorVersion(String major, String revision) {
		Properties properties = new Properties();
		properties.setProperty("mcreator", major);
		properties.setProperty("revision", revision);
		Launcher.version = new MCreatorVersionNumber(properties);
	}

	private static void setMCreatorVersion(String version) {
		Properties properties = new Properties();
		properties.setProperty("mcreator", version);
		Launcher.version = new MCreatorVersionNumber(properties);
	}

	private static Plugin plugin(String json) {
		return new Gson().fromJson(json, Plugin.class);
	}

	@AfterEach public void restoreVersion() {
		Launcher.version = null;
	}

	@Test public void fullVersionIsMatchedAgainstRangeWithRevision() {
		setMCreatorVersion("2026.4", "59984");
		assertEquals("2026.4.59984", Launcher.version.full);

		assertTrue(plugin("{\"id\":\"a\",\"supportedversions\":\"[2026.2,2027)\"}").isCompatible());
		assertTrue(plugin("{\"id\":\"b\",\"supportedversions\":\"[2026.4.59984]\"}").isCompatible());
		assertTrue(plugin("{\"id\":\"c\",\"supportedversions\":\"(0,2028)\"}").isCompatible());

		// bounds are precise down to the revision number
		assertFalse(plugin("{\"id\":\"d\",\"supportedversions\":\"[2026.4,2026.4.59983]\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"e\",\"supportedversions\":\"(2026.4.59984,2028)\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"f\",\"supportedversions\":\"[2027,)\"}").isCompatible());
	}

	@Test public void missingOrOlderReleasesPlayWell() {
		// no supportedversions key at all: unrestricted
		assertTrue(plugin("{\"id\":\"a\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"a\"}").isBuiltin());

		setMCreatorVersion("2026.3", "53400");
		assertEquals("2026.3.53400", Launcher.version.full);
		assertFalse(plugin("{\"id\":\"b\",\"supportedversions\":\"[2026.4,2027)\"}").isCompatible());
		assertTrue(plugin("{\"id\":\"b\",\"supportedversions\":\"(,2026.4)\"}").isCompatible());
	}

	@Test public void malformedRangeMakesPluginIncompatible() {
		setMCreatorVersion("2026.4", "59984");
		assertFalse(plugin("{\"id\":\"a\",\"supportedversions\":\"2026.4\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"b\",\"supportedversions\":\"[2027.0,2026.4]\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"c\",\"supportedversions\":\"\"}").isCompatible());
	}

	@Test public void legacyPyloNumericArraysAreSupported() {
		setMCreatorVersion("27.1-snapshot.1");
		// Pylo-format plugin metadata: compatible when the array contains the upstream major code 2026003
		Plugin legacy = plugin("{\"id\":\"a\",\"supportedversions\":[2026003, 2027001, 202400412345]}");
		assertEquals("[2026003,2027001,202400412345]", legacy.getSupportedVersions());
		assertNull(legacy.getSupportedVersionsError());
		assertTrue(legacy.isCompatible());
		assertTrue(plugin("{\"id\":\"a\",\"supportedversions\":[2026003]}").isCompatible());
		// the upstream legacy match applies to snapshots too
		setMCreatorVersion("27.1-snapshot.2");
		assertTrue(plugin("{\"id\":\"a\",\"supportedversions\":[2026004, 2026003]}").isCompatible());

		// other upstream release codes are not matched
		Plugin otherRelease = plugin("{\"id\":\"a\",\"supportedversions\":[2026004, 2027001, 202400412345]}");
		assertNull(otherRelease.getSupportedVersionsError());
		assertFalse(otherRelease.isCompatible());
		// fork-style range strings do not accept numeric Pylo codes
		assertFalse(plugin("{\"id\":\"a\",\"supportedversions\":\"[2026003]\"}").isCompatible());
		assertTrue(plugin("{\"id\":\"a\",\"supportedversions\":\"[27,28)\"}").isCompatible());

		// legacy entries must be integer numbers; bare numbers are neither ranges nor arrays
		assertNotNull(plugin("{\"id\":\"a\",\"supportedversions\":[2026003, \"x\"]}").getSupportedVersionsError());
		assertNotNull(plugin("{\"id\":\"a\",\"supportedversions\":[2026003.5]}").getSupportedVersionsError());
		Plugin numeric = plugin("{\"id\":\"a\",\"supportedversions\":2026004}");
		assertEquals("2026004", numeric.getSupportedVersions());
		assertNotNull(numeric.getSupportedVersionsError());
		assertFalse(numeric.isCompatible());
	}

	@Test public void semanticVersionsAndSnapshotsMatchRanges() {
		setMCreatorVersion("27.1-snapshot.3");
		assertEquals("27.1-snapshot.3", Launcher.version.full);
		assertTrue(plugin("{\"id\":\"a\",\"supportedversions\":\"[27,28)\"}").isCompatible());
		assertTrue(plugin("{\"id\":\"b\",\"supportedversions\":\"[27.1-snapshot.3]\"}").isCompatible());
		assertTrue(plugin("{\"id\":\"c\",\"supportedversions\":\"[27.1-snapshot.3,27.2)\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"d\",\"supportedversions\":\"[27.1-snapshot.4,28)\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"e\",\"supportedversions\":\"[27.2,28)\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"f\",\"supportedversions\":\"[28,29)\"}").isCompatible());

		setMCreatorVersion("27.1.4");
		assertEquals("27.1.4", Launcher.version.full);
		assertTrue(plugin("{\"id\":\"a\",\"supportedversions\":\"[27,28)\"}").isCompatible());
		assertTrue(plugin("{\"id\":\"b\",\"supportedversions\":\"[27.1.4]\"}").isCompatible());
		assertTrue(plugin("{\"id\":\"c\",\"supportedversions\":\"[27.1,27.2)\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"d\",\"supportedversions\":\"[27.1.5,28)\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"e\",\"supportedversions\":\"[27,27.1.4)\"}").isCompatible());

		setMCreatorVersion("28.0.0-snapshot.1");
		// a snapshot sorts below its release number: plain interval comparison keeps it inside [27,28)
		assertTrue(plugin("{\"id\":\"a\",\"supportedversions\":\"[27,28)\"}").isCompatible());
		assertFalse(plugin("{\"id\":\"b\",\"supportedversions\":\"[28,29)\"}").isCompatible());
		assertTrue(plugin("{\"id\":\"c\",\"supportedversions\":\"[28-snapshot.1,29)\"}").isCompatible());
	}

}
