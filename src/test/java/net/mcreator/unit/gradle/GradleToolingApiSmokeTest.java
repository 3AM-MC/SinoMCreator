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

package net.mcreator.unit.gradle;

import org.gradle.tooling.CancellationTokenSource;
import org.gradle.tooling.GradleConnector;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Guards the runtime classpath of the bundled Gradle Tooling API. Compiling against the Gradle distribution jars
 * alone is not enough: the consumer side of the Tooling API needs Gradle's internal support classes at runtime,
 * which the standalone {@code gradle-tooling-api} jar from the distribution does not contain.
 */
public class GradleToolingApiSmokeTest {

	@Test
	void cancellationTokenSourceCanBeCreated() {
		CancellationTokenSource source = GradleConnector.newCancellationTokenSource();
		assertNotNull(source.token());
		assertFalse(source.token().isCancellationRequested());
		source.cancel();
		assertTrue(source.token().isCancellationRequested());
	}

	@Test
	void connectorCanBeCreated() {
		GradleConnector connector = GradleConnector.newConnector();
		assertNotNull(connector);
		connector.disconnect();
	}

}
