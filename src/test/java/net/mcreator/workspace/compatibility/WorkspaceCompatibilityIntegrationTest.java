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

package net.mcreator.workspace.compatibility;

import net.mcreator.Launcher;
import net.mcreator.blockly.data.BlocklyLoader;
import net.mcreator.element.GeneratableElement;
import net.mcreator.element.ModElementType;
import net.mcreator.element.ModElementTypeLoader;
import net.mcreator.generator.Generator;
import net.mcreator.generator.GeneratorConfiguration;
import net.mcreator.generator.GeneratorFlavor;
import net.mcreator.integration.TestWorkspaceDataProvider;
import net.mcreator.io.LoggingSystem;
import net.mcreator.io.net.analytics.GoogleAnalytics;
import net.mcreator.minecraft.DataListLoader;
import net.mcreator.plugin.PluginLoader;
import net.mcreator.plugin.modapis.ModAPIManager;
import net.mcreator.preferences.PreferencesManager;
import net.mcreator.ui.MCreatorApplication;
import net.mcreator.ui.help.HelpLoader;
import net.mcreator.ui.init.*;
import net.mcreator.ui.laf.themes.ThemeManager;
import net.mcreator.util.MCreatorVersionNumber;
import net.mcreator.util.TerribleModuleHacks;
import net.mcreator.util.TestUtil;
import net.mcreator.util.UTF8Forcer;
import net.mcreator.workspace.Workspace;
import net.mcreator.workspace.elements.VariableTypeLoader;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for the compatibility conversion of newer workspaces. Uses its own lightweight bootstrap instead of
 * {@link net.mcreator.integration.IntegrationTestSetup} so it can also run where the JCEF WebView cannot start.
 */
public class WorkspaceCompatibilityIntegrationTest {

	@BeforeAll static void setup() throws Exception {
		LoggingSystem.init();
		TestUtil.enterTestingMode(() -> {
		});
		TerribleModuleHacks.openAllFor(ClassLoader.getSystemClassLoader().getUnnamedModule());
		TerribleModuleHacks.openMCreatorRequirements();
		UTF8Forcer.forceGlobalUTF8();
		System.setProperty("jdk.xml.maxElementDepth", "0");
		System.setProperty("javax.xml.accessExternalDTD", "");

		Properties conf = new Properties();
		conf.load(Launcher.class.getResourceAsStream("/mcreator.conf"));
		Launcher.version = new MCreatorVersionNumber(conf);

		PreferencesManager.init();
		PreferencesManager.PREFERENCES.backups.workspaceAutosaveInterval.set(2000);
		PreferencesManager.PREFERENCES.backups.enableLocalHistory.set(false);
		PreferencesManager.PREFERENCES.ui.nativeFileChooser.set(false);
		GoogleAnalytics.ANALYTICS_ENABLED = false;
		MCreatorApplication.isInternet = MCreatorApplication.WEB_API.initAPI();

		PluginLoader.initInstance();
		ThemeManager.loadThemes();
		UIRES.preloadImages();
		ThemeManager.applySelectedTheme();
		HelpLoader.preloadCache();
		BlockItemIcons.init();
		DataListLoader.preloadCache();
		L10N.initTranslations();
		ImageMakerTexturesCache.init();
		ArmorMakerTexturesCache.init();
		ModAPIManager.initAPIs();
		VariableTypeLoader.loadVariableTypes();
		BlocklyJavaScriptsLoader.init();
		BlocklyToolboxesLoader.init();
		BlocklyLoader.init();
		EntityAnimationsLoader.init();
		ModElementTypeLoader.loadModElements();

		Set<String> fileNames = PluginLoader.INSTANCE.getResources(Pattern.compile("generator\\.yaml"));
		for (String generator : fileNames) {
			generator = generator.replace("/generator.yaml", "");
			Generator.GENERATOR_CACHE.put(generator, new GeneratorConfiguration(generator));
		}
	}

	@Test void convertNewerWorkspaceBacksUpAndRemovesUnsupportedElements(@TempDir File tempDir) throws Exception {
		GeneratorConfiguration generatorConfiguration = GeneratorConfiguration.getRecommendedGeneratorForBaseLanguage(
				Generator.GENERATOR_CACHE.values(), GeneratorFlavor.BaseLanguage.JAVA);
		assertNotNull(generatorConfiguration);

		try (Workspace workspace = TestWorkspaceDataProvider.createTestWorkspace(tempDir, generatorConfiguration,
				true, false, null)) {
			List<GeneratableElement> blocks = TestWorkspaceDataProvider.getModElementExamplesFor(workspace,
					ModElementType.BLOCK, false, new Random(0));

			GeneratableElement supported = blocks.getFirst();
			workspace.addModElement(supported.getModElement());
			workspace.getModElementManager().storeModElement(supported);

			GeneratableElement unsupported = blocks.get(1);
			workspace.addModElement(unsupported.getModElement());
			workspace.getModElementManager().storeModElement(unsupported);
			String unsupportedName = unsupported.getModElement().getName();
			String supportedName = supported.getModElement().getName();

			long newerVersion = Launcher.version.versionlong + 1;
			workspace.setMCreatorVersion(newerVersion);
			assertTrue(WorkspaceCompatibility.isNewerWorkspace(newerVersion));

			// 1. full backup must be created before anything is removed, and it must still contain the element
			File backup = WorkspaceCompatibility.createBackup(workspace);
			assertTrue(backup.isFile());
			assertTrue(backup.length() > 0);
			try (ZipFile zip = new ZipFile(backup)) {
				assertNotNull(zip.getEntry("test_mod.mcreator"));
				assertTrue(zip.stream().anyMatch(
								entry -> entry.getName().startsWith("elements/") && entry.getName()
										.contains(unsupportedName)),
						"backup must contain the unsupported element: " + zip.stream().map(ZipEntry::getName).toList());
			}

			// 2. conversion removes only the listed unsupported element and saves the workspace for this version
			List<String> failures = WorkspaceCompatibility.removeAndFinalize(workspace,
					List.of(unsupported.getModElement()));
			assertTrue(failures.isEmpty(), () -> "unexpected failures: " + failures);

			assertNull(workspace.getModElementByName(unsupportedName));
			assertNotNull(workspace.getModElementByName(supportedName));
			assertEquals(Launcher.version.versionlong, workspace.getMCreatorVersion());
			assertTrue(workspace.isCompatibilityConversionApplied());
			assertTrue(workspace.isRegenerateRequired());

			String persisted = Files.readString(new File(workspace.getWorkspaceFolder(), "test_mod.mcreator").toPath(),
					StandardCharsets.UTF_8);
			assertFalse(persisted.contains("\"" + unsupportedName + "\""),
					"removed element must not be persisted anymore");
			assertTrue(persisted.contains("\"mcreatorVersion\": " + Launcher.version.versionlong),
					"workspace version on disk must be updated to the current version");

			// 3. opening the converted workspace again is no longer a compatibility conversion
			try (Workspace reopened = Workspace.readFromFS(
					new File(workspace.getWorkspaceFolder(), "test_mod.mcreator"), null)) {
				assertNotNull(reopened.getModElementByName(supportedName));
				assertNull(reopened.getModElementByName(unsupportedName));
				assertFalse(reopened.isCompatibilityConversionApplied());
				assertFalse(WorkspaceCompatibility.isNewerWorkspace(reopened.getMCreatorVersion()));
			}
		}
	}

}
