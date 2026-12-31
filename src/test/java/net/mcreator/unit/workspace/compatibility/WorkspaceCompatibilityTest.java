/*
 * SinoMCreator (https://sinomcreator.example)
 * Copyright (C) 2026 Pylo and contributors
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

package net.mcreator.unit.workspace.compatibility;

import net.mcreator.workspace.compatibility.WorkspaceCompatibility;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

public class WorkspaceCompatibilityTest {

	private static final String[] TRANSLATION_KEYS = { "title", "header", "unsupported_elements",
			"no_unsupported_elements", "element_entry", "backup_note", "remove_and_open", "continue_and_open",
			"cancel", "backup_failed_title", "backup_failed_message", "removal_failed_title",
			"removal_failed_message" };

	@Test public void onlyNewerWorkspacesAreConverted() {
		long current = 27_000_000_000_000L; // epoch encoded keys, as used since 27.0.0
		assertTrue(WorkspaceCompatibility.isNewerWorkspace(current + 1, current));
		assertFalse(WorkspaceCompatibility.isNewerWorkspace(current, current));
		assertFalse(WorkspaceCompatibility.isNewerWorkspace(current - 1, current));
		assertFalse(WorkspaceCompatibility.isNewerWorkspace(202600459984L, current)); // legacy 2026.4 key
	}

	@Test public void onlyMissingModElementTypesAreConvertible() {
		Map<String, Collection<String>> onlyTypes = new LinkedHashMap<>();
		onlyTypes.put("Mod element types", List.of("future_type"));
		assertTrue(WorkspaceCompatibility.isOnlyMissingModElementTypes(onlyTypes));

		Map<String, Collection<String>> typesAndAPIs = new LinkedHashMap<>();
		typesAndAPIs.put("APIs", List.of("future_api"));
		typesAndAPIs.put("Mod element types", List.of("future_type"));
		assertFalse(WorkspaceCompatibility.isOnlyMissingModElementTypes(typesAndAPIs));

		Map<String, Collection<String>> typesAndVariableTypes = new LinkedHashMap<>();
		typesAndVariableTypes.put("Mod element types", List.of("future_type"));
		typesAndVariableTypes.put("Variable types", List.of("future_variable_type"));
		assertFalse(WorkspaceCompatibility.isOnlyMissingModElementTypes(typesAndVariableTypes));

		Map<String, Collection<String>> otherKey = new LinkedHashMap<>();
		otherKey.put("APIs", List.of("future_type"));
		assertFalse(WorkspaceCompatibility.isOnlyMissingModElementTypes(otherKey));
		assertFalse(WorkspaceCompatibility.isOnlyMissingModElementTypes(Map.of()));
	}

	@Test public void compatibilityDialogTranslationsExistInBothLocales() throws Exception {
		// Language files live in a plugin folder, so read them from the project directory
		for (String locale : new String[] { "en_GB", "zh_CN" }) {
			Path langFile = Path.of("plugins/mcreator-localization/lang/texts_" + locale + ".properties");
			assertTrue(Files.isRegularFile(langFile), "Missing language file " + langFile.toAbsolutePath());
			Properties properties = new Properties();
			try (InputStream in = Files.newInputStream(langFile)) {
				properties.load(in);
			}
			for (String key : TRANSLATION_KEYS) {
				String fullKey = "dialog.workspace.compatibility." + key;
				String value = properties.getProperty(fullKey);
				assertNotNull(value, "Missing " + fullKey + " in " + locale);
				assertFalse(value.isBlank(), "Blank " + fullKey + " in " + locale);
			}
		}
	}

}
