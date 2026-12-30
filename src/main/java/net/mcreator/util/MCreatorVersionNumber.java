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

package net.mcreator.util;

import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.net.URL;
import java.util.Enumeration;
import java.util.Properties;
import java.util.jar.Attributes;
import java.util.jar.Manifest;

/**
 * Version supplied by mcreator.conf.
 * <p>Release versions use {@code major.minor.patch}, for example {@code 27.1.4}. Snapshots append
 * {@code -snapshot.<number>}, for example {@code 27.1-snapshot.3} (the omitted patch is zero).
 * The old {@code mcreator=2026.4} + {@code revision=59984} pair is still accepted and produces
 * {@code 2026.4.59984}.</p>
 * <p>{@link #versionlong} remains a monotonic numeric key for workspace files. Its encoding is separate
 * from the display version: a new epoch keeps new keys above old workspace keys, and the final digit group
 * places snapshots before their corresponding release.</p>
 */
public class MCreatorVersionNumber {

	private static final String buildFormat = "wwuHH";
	private static final String VERSION_PATTERN =
			"[0-9]+\\.[0-9]+(\\.[0-9]+)?(-[0-9A-Za-z-]+(\\.[0-9A-Za-z-]+)*)?";

	// Workspace key layout: epoch + major * 10^13 + minor * 10^10 + patch * 10^4 + stage.
	// Old keys were (major * 1000 + minor) * 10^5 + build and are well below the epoch.
	private static final long WORKSPACE_VERSION_EPOCH = 1_000_000_000_000_000L;
	private static final long WORKSPACE_MAJOR_UNIT = 10_000_000_000_000L;
	private static final long WORKSPACE_MINOR_UNIT = 10_000_000_000L;
	private static final long WORKSPACE_PATCH_UNIT = 10_000L;
	private static final long WORKSPACE_RELEASE_STAGE = 9_999L;

	public final String full;
	public final String majorVersion;
	public final String minorVersion;
	public final String patchVersion;
	/**
	 * @deprecated legacy update metadata calls this the release line ({@code major.minor});
	 * use {@link #majorVersion} for the major component.
	 */
	@Deprecated public final String major;
	/**
	 * The third numeric component when present in the configured version, otherwise null.
	 * Snapshots such as {@code 27.1-snapshot.3} implicitly have patch zero.
	 */
	public final String revision;
	public final String build;
	public final boolean snapshot;
	private final boolean development;

	/** Legacy update metadata key derived from the major and minor components. */
	public final long majorlong;
	/** Legacy update metadata key for the patch component. */
	public final long buildlong;
	/** Monotonic internal key stored in workspace files (not a version display string). */
	public final long versionlong;

	public MCreatorVersionNumber(Properties properties) {
		String configured = properties.getProperty("mcreator");
		if (configured == null || configured.trim().isEmpty()) {
			throw new IllegalArgumentException("Missing SinoMCreator version in mcreator.conf");
		}
		configured = configured.trim();

		String revisionProperty = properties.getProperty("revision");
		revisionProperty = revisionProperty == null ? "" : revisionProperty.trim();
		if (!revisionProperty.isEmpty() && !revisionProperty.matches("[0-9]+")) {
			throw new IllegalArgumentException("Invalid SinoMCreator revision in mcreator.conf: " + revisionProperty);
		}

		String configuredVersion;
		if (!revisionProperty.isEmpty()) {
			// Keep supporting the old configuration layout while rejecting ambiguous combinations.
			if (!configured.matches("[0-9]+\\.[0-9]+")) {
				throw new IllegalArgumentException(
						"Legacy revision in mcreator.conf requires mcreator=major.minor, got: " + configured);
			}
			configuredVersion = configured + "." + revisionProperty;
		} else {
			configuredVersion = configured;
		}
		this.full = configuredVersion;

		if (!full.matches(VERSION_PATTERN)) {
			throw new IllegalArgumentException("Invalid SinoMCreator version in mcreator.conf: '" + full + "'");
		}

		int separator = full.indexOf('-');
		String core = separator < 0 ? full : full.substring(0, separator);
		String prerelease = separator < 0 ? null : full.substring(separator + 1);
		String[] coreParts = core.split("\\.", -1);
		if (coreParts.length < 2 || coreParts.length > 3 || (prerelease == null && coreParts.length != 3)) {
			throw new IllegalArgumentException(
					"Invalid SinoMCreator version '" + full + "': expected major.minor.patch or major.minor-snapshot.<number>");
		}

		long majorNumber;
		long minorNumber;
		long patchNumber;
		try {
			majorNumber = Long.parseLong(coreParts[0]);
			minorNumber = Long.parseLong(coreParts[1]);
			patchNumber = coreParts.length == 3 ? Long.parseLong(coreParts[2]) : 0L;
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("SinoMCreator version '" + full + "' is too large", e);
		}

		if (majorNumber > 922_000L || minorNumber > 999 || patchNumber > 999_999) {
			throw new IllegalArgumentException(
					"SinoMCreator version '" + full + "' exceeds the supported major/minor/patch range");
		}

		this.majorVersion = coreParts[0];
		this.minorVersion = coreParts[1];
		this.patchVersion = coreParts.length == 3 ? coreParts[2] : "0";
		this.major = coreParts[0] + "." + coreParts[1];
		this.revision = coreParts.length == 3 ? coreParts[2] : null;
		this.build = this.patchVersion;
		this.snapshot = prerelease != null;
		this.buildlong = patchNumber;
		this.majorlong = majorNumber * 1_000L + minorNumber;

		// Running from source (no packaged manifest) keeps development conveniences such as
		// building on save and devtools. Packaged applications always have MCreator-Version.
		boolean packaged = false;
		try {
			Enumeration<URL> resources = MCreatorVersionNumber.class.getClassLoader()
					.getResources("META-INF/MANIFEST.MF");
			while (resources.hasMoreElements()) {
				try (InputStream stream = resources.nextElement().openStream()) {
					Manifest manifest = new Manifest(stream);
					Attributes attributes = manifest.getMainAttributes();
					if (attributes.getValue("MCreator-Version") != null) {
						packaged = true;
						break;
					}
				}
			}
		} catch (Exception ignored) {
		}
		this.development = !packaged;

		long stage = WORKSPACE_RELEASE_STAGE;
		if (prerelease != null) {
			stage = 0L;
			if (prerelease.startsWith("snapshot.")) {
				String index = prerelease.substring("snapshot.".length());
				if (index.matches("[0-9]+")) {
					try {
						stage = Long.parseLong(index);
					} catch (NumberFormatException e) {
						throw new IllegalArgumentException(
								"Snapshot index in SinoMCreator version '" + full + "' is too large");
					}
					if (stage >= WORKSPACE_RELEASE_STAGE) {
						throw new IllegalArgumentException("Snapshot index in SinoMCreator version '" + full
								+ "' must be below " + WORKSPACE_RELEASE_STAGE);
					}
				}
			}
		}

		try {
			long key = WORKSPACE_VERSION_EPOCH;
			key = Math.addExact(key, Math.multiplyExact(majorNumber, WORKSPACE_MAJOR_UNIT));
			key = Math.addExact(key, Math.multiplyExact(minorNumber, WORKSPACE_MINOR_UNIT));
			key = Math.addExact(key, Math.multiplyExact(patchNumber, WORKSPACE_PATCH_UNIT));
			key = Math.addExact(key, stage);
			this.versionlong = key;
		} catch (ArithmeticException e) {
			throw new IllegalArgumentException(
					"SinoMCreator version '" + full + "' is too large for workspace version encoding");
		}
	}

	public boolean isSnapshot() {
		return snapshot;
	}

	public boolean isDevelopment() {
		return development;
	}

	public String getMajorString() {
		return full;
	}

	public String getFullString() {
		return full;
	}

	@Override public String toString() {
		return this.getFullString() + " - " + versionlong;
	}

	public static boolean isBuildNumberDevelopment(long full) {
		if (full >= WORKSPACE_VERSION_EPOCH) {
			return false;
		}
		return full % (long) Math.pow(10, buildFormat.length()) == Integer.parseInt(
				StringUtils.repeat('9', buildFormat.length()));
	}

	public static long majorStringToLong(String major) {
		String[] parts = major.split("\\.");
		long majorA = Long.parseLong(parts[0]);
		long majorB = parts.length > 1 ? Long.parseLong(parts[1]) : 0L;
		return majorA * 1_000L + majorB;
	}

}
