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

package net.mcreator.unit.util;

import net.mcreator.util.MCreatorVersionNumber;
import net.mcreator.util.VersionRange;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class MCreatorVersionNumberTest {

	private static MCreatorVersionNumber version(String value) {
		Properties properties = new Properties();
		properties.setProperty("mcreator", value);
		return new MCreatorVersionNumber(properties);
	}

	@Test public void releaseVersionsUseMajorMinorPatch() {
		MCreatorVersionNumber version = version("27.1.4");
		assertEquals("27.1.4", version.full);
		assertEquals("27.1.4", version.getFullString());
		assertEquals("27.1.4", version.getMajorString());
		assertEquals("27", version.majorVersion);
		assertEquals("1", version.minorVersion);
		assertEquals("4", version.patchVersion);
		assertEquals("27.1", version.major); // legacy update metadata key
		assertEquals("4", version.build);
		assertEquals("4", version.revision);
		assertFalse(version.isSnapshot());
		assertEquals(27001L, version.majorlong);
		assertEquals(4L, version.buildlong);
	}

	@Test public void snapshotVersionsHaveNoBuildTimestampSuffix() {
		MCreatorVersionNumber version = version("27.1-snapshot.3");
		assertEquals("27.1-snapshot.3", version.full);
		assertEquals("27.1-snapshot.3", version.getFullString());
		assertEquals("27.1-snapshot.3", version.getMajorString());
		assertEquals("27", version.majorVersion);
		assertEquals("1", version.minorVersion);
		assertEquals("0", version.patchVersion);
		assertEquals("27.1", version.major);
		assertEquals("0", version.build);
		assertNull(version.revision);
		assertTrue(version.isSnapshot());
		assertFalse(version.full.contains(" EAP"));
		assertFalse(version.full.matches(".*[0-9]{4}$"));

		MCreatorVersionNumber withPatch = version("27.1.4-snapshot.12");
		assertEquals("27.1.4-snapshot.12", withPatch.full);
		assertEquals("4", withPatch.patchVersion);
		assertTrue(withPatch.isSnapshot());
	}

	@Test public void snapshotAndReleaseVersionsFitRanges() {
		VersionRange line = VersionRange.parse("[27,28)");
		assertTrue(line.contains(version("27.1-snapshot.3").full));
		assertTrue(line.contains(version("27.1.4").full));
		assertTrue(line.contains(version("28.0.0-snapshot.1").full)); // snapshot sorts below 28
		assertTrue(VersionRange.parse("[27.1-snapshot.3]").contains(version("27.1-snapshot.3").full));
		assertFalse(VersionRange.parse("[27.1-snapshot.3]").contains(version("27.1-snapshot.4").full));
	}

	@Test public void legacyConfigurationLayoutStillWorks() {
		Properties properties = new Properties();
		properties.setProperty("mcreator", "2026.4");
		properties.setProperty("revision", "59984");
		MCreatorVersionNumber legacy = new MCreatorVersionNumber(properties);
		MCreatorVersionNumber current = version("2026.4.59984");
		assertEquals("2026.4.59984", legacy.full);
		assertEquals(current.full, legacy.full);
		assertEquals(current.versionlong, legacy.versionlong);
		assertFalse(legacy.isSnapshot());
		assertEquals(2026L, legacy.versionlong / 10_000_000_000_000L - 100L);
	}

	@Test public void workspaceVersionKeysAreMonotonic() {
		String[] ordered = { "26.12.99", "27.0.0-snapshot.1", "27.0.0-snapshot.2", "27.0.0", "27.0.1-snapshot.1",
				"27.0.1", "27.1.0-snapshot.1", "27.1-snapshot.2", "27.1.0", "27.1.4", "28.0.0-snapshot.1", "28.0.0" };
		long previous = Long.MIN_VALUE;
		for (String value : ordered) {
			long key = version(value).versionlong;
			assertTrue(key > previous, value + " should sort after the previous version");
			previous = key;
		}
		// new keys are always above old workspace keys, so existing workspaces upgrade normally
		long oldKey = 2026L * 1000L * 100_000L + 4L * 100_000L + 59984L;
		assertTrue(version("27.0.0-snapshot.1").versionlong > oldKey);
		assertTrue(version("26.12.99").versionlong > oldKey);
		assertTrue(version("27.1.4").versionlong > version("27.1.0-snapshot.1").versionlong);
	}

	@Test public void legacyDevelopmentBuildKeysAreStillRecognized() {
		assertTrue(MCreatorVersionNumber.isBuildNumberDevelopment(202600499999L));
		assertFalse(MCreatorVersionNumber.isBuildNumberDevelopment(202600459984L));
		assertFalse(MCreatorVersionNumber.isBuildNumberDevelopment(version("27.1.4").versionlong));
		assertFalse(MCreatorVersionNumber.isBuildNumberDevelopment(version("27.1-snapshot.3").versionlong));
	}

	@Test public void invalidVersionsAreRejected() {
		String[] invalid = { "", "   ", "EAP 2026.4.5307", "2026.4 EAP", "2026", "2026.4",
				"27.1.0.1", "27.1-snapshot.", "27.1.0-", "27.1.0-snapshot_3", "a.b.c",
				"27.1-snapshot.9999", "27.1-snapshot.10000", "27.1.1000000", "2026.1000.0" };
		for (String value : invalid) {
			assertThrows(IllegalArgumentException.class, () -> version(value),
					"Expected rejection of: " + value);
		}
		assertThrows(IllegalArgumentException.class, () -> new MCreatorVersionNumber(new Properties()));

		Properties conflicting = new Properties();
		conflicting.setProperty("mcreator", "27.1.4");
		conflicting.setProperty("revision", "5");
		assertThrows(IllegalArgumentException.class, () -> new MCreatorVersionNumber(conflicting));
	}

}
