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

package net.mcreator.plugin;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import net.mcreator.Launcher;
import net.mcreator.util.VersionRange;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.File;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

/**
 * <p>A Plugin is a mod for MCreator allowing to alter, improve or extend features. Most of elements inside MCreator are plugin driven.</p>
 */
public class Plugin implements Comparable<Plugin> {

	/**
	 * Upstream (Pylo) major version code that legacy numeric plugin declarations are matched against.
	 * Upstream encodes major.minor as major * 1000 + minor, so 2026.3 is 2026003.
	 * Plugins declaring the legacy JSON array format are considered compatible while it contains this value.
	 * Update this constant when the upstream main branch bumps its version.
	 */
	public static final long LEGACY_UPSTREAM_MAJOR = 2026003L;

	transient File file;
	transient boolean builtin;
	@Nullable transient String loaded_failure = null; // indicates if plugin was fully loaded without any errors

	String id;

	/**
	 * Higher weight means the plugin will load earlier and its files will override files from plugins with lower weight
	 */
	private int weight = 0;

	/**
	 * Either a version range expression string (e.g. {@code "[2026.2,2027)"}) or a legacy Pylo JSON array
	 * of numeric version codes (e.g. {@code [2026003, 2027001]}).
	 */
	@Nullable private JsonElement supportedversions;

	private PluginInfo info;

	@Nullable private String javaplugin;

	// Prevent direct instantiation outside internal plugin system by making a private constructor
	private Plugin() {
	}

	public File getFile() {
		return file;
	}

	/**
	 * MCreator detects if a plugin is included or not. This method is mainly used with plugins in preferences.
	 *
	 * @return <p>The plugin is builtin, so included with MCreator.</p>
	 */
	public boolean isBuiltin() {
		return builtin;
	}

	/**
	 * A plugin is loaded when all plugin dependencies are present and plugin loaded without errors.
	 *
	 * @return <p>The plugin is loaded.</p>
	 */
	public boolean isLoaded() {
		return loaded_failure == null;
	}

	/**
	 * The ID is the plugin's registry name. It is used to differentiate each plugin in the code.
	 * A plugin defines its own ID.
	 *
	 * @return <p>The plugin's ID</p>
	 */
	public String getID() {
		return id;
	}

	/**
	 * It returns a {@link PluginInfo} object containing additional and optional info about the plugin.
	 * This object is only used inside the plugin panel.
	 *
	 * @return <p> Other info about the plugin</p>
	 */
	public PluginInfo getInfo() {
		return info;
	}

	/**
	 * <p>The weight of a plugin is its priority to be loaded. Higher this value is, higher its priority is.
	 * This also determines how MCreator loads plugins. After MCreator has detected all plugins, it will check
	 * for their weight and then, load plugins with the highest value first. It can be used to override another plugin,
	 * but the value should never be higher than 10 as this is the value or core plugins.</p>
	 *
	 * @return <p>The weight of the plugin</p>
	 */
	public int getWeight() {
		return weight;
	}

	/**
	 * <p>The plugin is compatible when the full version of MCreator used (for example 2026.4.59984) is contained in
	 * the supported versions range expression, such as <code>[2026.2,2027)</code>, <code>[2026.4.59984]</code>
	 * or <code>(0,2028)</code>. Multiple ranges can be joined with a comma to form a union.</p>
	 * <p>Plugins using the legacy Pylo numeric array format (for example <code>[2026003, 2027001]</code>)
	 * are compatible when the array contains {@link #LEGACY_UPSTREAM_MAJOR}.</p>
	 * <p>When the supported versions expression is null, the plugin is compatible with all versions of MCreator.</p>
	 *
	 * @return <p>If the plugin is compatible with the version used.</p>
	 */
	public boolean isCompatible() {
		// If supported versions is null, plugin is compatible with all versions
		if (supportedversions == null)
			return true;

		if (supportedversions.isJsonArray())
			return containsLegacyCompatibleCode(supportedversions.getAsJsonArray());

		if (!isRangeExpression())
			return false; // bare numbers are not range expressions

		try {
			return VersionRange.parse(supportedversions.getAsString()).contains(Launcher.version.full);
		} catch (IllegalArgumentException e) {
			return false; // malformed expressions are reported by PluginLoader.validatePlugin
		}
	}

	/**
	 * Checks whether the supportedversions metadata is well-formed: either a version range expression
	 * accepted by {@link VersionRange#parse(String)}, or a legacy Pylo array of integer version codes.
	 *
	 * @return <p>null when valid or not specified, otherwise a description of the problem</p>
	 */
	@Nullable public String getSupportedVersionsError() {
		if (supportedversions == null)
			return null;
		if (supportedversions.isJsonArray()) {
			for (JsonElement version : supportedversions.getAsJsonArray()) {
				if (!isIntegralNumber(version))
					return "legacy supportedversions entries must be integer numbers";
			}
			return null;
		}
		if (!isRangeExpression())
			return "supportedversions must be a range expression or a legacy numeric array";
		try {
			VersionRange.parse(supportedversions.getAsString());
			return null;
		} catch (IllegalArgumentException e) {
			return e.getMessage();
		}
	}

	private boolean isRangeExpression() {
		return supportedversions != null && supportedversions.isJsonPrimitive() && supportedversions.getAsJsonPrimitive()
				.isString();
	}

	private static boolean containsLegacyCompatibleCode(JsonArray versions) {
		for (JsonElement version : versions) {
			if (isIntegralNumber(version) && version.getAsBigInteger().equals(BigInteger.valueOf(LEGACY_UPSTREAM_MAJOR)))
				return true;
		}
		return false;
	}

	private static boolean isIntegralNumber(JsonElement element) {
		if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber())
			return false;
		try {
			element.getAsBigInteger();
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	/**
	 * @return <p>The version range expression of supported MCreator versions (or the JSON text of a legacy numeric
	 * array), or null if not specified</p>
	 */
	@Nullable public String getSupportedVersions() {
		if (supportedversions == null)
			return null;
		return isRangeExpression() ? supportedversions.getAsString() : supportedversions.toString();
	}

	/**
	 * @return <p>The MCreator's version when builtin and the plugin's version in the other case</p>
	 */
	public String getPluginVersion() {
		if (isBuiltin()) {
			return Launcher.version.getFullString();
		}

		return info.getVersion();
	}

	public URL toURL() throws MalformedURLException {
		if (file.isDirectory()) {
			return file.toURI().toURL();
		} else {
			return URI.create("jar:" + file.toURI() + "!/").toURL();
		}
	}

	@Nullable public String getLoadFailure() {
		return loaded_failure;
	}

	public boolean isJavaPlugin() {
		return javaplugin != null;
	}

	@Nullable public String getJavaPlugin() {
		return javaplugin;
	}

	@Override public String toString() {
		return "Plugin{" + "file=" + file + ", id='" + id + '\'' + '}';
	}

	@Override public boolean equals(Object element) {
		return element instanceof Plugin && id.equals(((Plugin) element).getID());
	}

	@Override public int hashCode() {
		return id.hashCode();
	}

	@Override public int compareTo(@Nonnull Plugin p) {
		return p.weight - weight;
	}

}
