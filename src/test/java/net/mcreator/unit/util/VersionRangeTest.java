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

import net.mcreator.util.VersionRange;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class VersionRangeTest {

	@Test public void halfOpenRange() {
		VersionRange range = VersionRange.parse("[2026.2,2027)");
		assertTrue(range.contains("2026.2"));
		assertTrue(range.contains("2026.2.0"));
		assertTrue(range.contains("2026.4.59984"));
		assertTrue(range.contains("2026.99"));
		assertFalse(range.contains("2026.1.99999"));
		assertFalse(range.contains("2027"));
		assertFalse(range.contains("2027.0.0"));
		assertFalse(range.contains("2025.9.9"));
		assertEquals("[2026.2,2027)", range.toString());
	}

	@Test public void exactVersion() {
		VersionRange range = VersionRange.parse("[2026.4.59984]");
		assertTrue(range.contains("2026.4.59984"));
		assertTrue(range.contains("2026.04.59984")); // leading zeros are not significant in numeric comparison
		assertFalse(range.contains("2026.4.59983"));
		assertFalse(range.contains("2026.4.59985"));
		assertFalse(range.contains("2026.4.59984.1"));
		assertFalse(range.contains("2026.4"));
	}

	@Test public void openRange() {
		VersionRange range = VersionRange.parse("(0,2028)");
		assertTrue(range.contains("2026.4.59984"));
		assertTrue(range.contains("0.0.1"));
		assertTrue(range.contains("2027.12.99999"));
		assertFalse(range.contains("0"));
		assertFalse(range.contains("0.0"));
		assertFalse(range.contains("2028"));
		assertFalse(range.contains("2028.0.1"));
	}

	@Test public void inclusiveAndExclusiveBounds() {
		VersionRange inclusive = VersionRange.parse("[2026.4,2026.5]");
		assertTrue(inclusive.contains("2026.4"));
		assertTrue(inclusive.contains("2026.4.0"));
		assertTrue(inclusive.contains("2026.5"));
		assertFalse(inclusive.contains("2026.5.1"));
		assertFalse(inclusive.contains("2026.3.99999"));

		VersionRange exclusive = VersionRange.parse("(2026.4,2026.5)");
		assertFalse(exclusive.contains("2026.4"));
		assertFalse(exclusive.contains("2026.4.0"));
		assertTrue(exclusive.contains("2026.4.1"));
		assertTrue(exclusive.contains("2026.4.59984"));
		assertFalse(exclusive.contains("2026.5"));

		VersionRange upperInclusive = VersionRange.parse("(2026.4,2026.5]");
		assertFalse(upperInclusive.contains("2026.4"));
		assertTrue(upperInclusive.contains("2026.5"));
		assertFalse(upperInclusive.contains("2026.5.0.1"));
	}

	@Test public void multipleComponentsCompareNumerically() {
		// "10" must be greater than "9" (string comparison would get this wrong)
		assertTrue(VersionRange.parse("[2026.9,2026.11)").contains("2026.10"));
		assertTrue(VersionRange.parse("[2026.10,2026.11)").contains("2026.10"));
		assertFalse(VersionRange.parse("[2026.10,2026.11)").contains("2026.9"));
		// 2026.9.99999 sits between 2026.9 and 2026.10
		assertTrue(VersionRange.parse("[2026.9,2026.10)").contains("2026.9.99999"));
		assertFalse(VersionRange.parse("[2026.9,2026.10)").contains("2026.10"));
		// missing components count as zero
		assertTrue(VersionRange.parse("[2026.4.0]").contains("2026.4"));
		assertTrue(VersionRange.parse("[2026.4]").contains("2026.4.0"));
	}

	@Test public void unboundedSidesAndUnion() {
		assertTrue(VersionRange.parse("[2026.4,)").contains("2026.4"));
		assertTrue(VersionRange.parse("[2026.4,)").contains("9999.1.1"));
		assertFalse(VersionRange.parse("[2026.4,)").contains("2026.3.99999"));

		assertTrue(VersionRange.parse("(,2026.4)").contains("1.0"));
		assertFalse(VersionRange.parse("(,2026.4)").contains("2026.4"));
		assertFalse(VersionRange.parse("(,2026.4)").contains("2026.4.0.1"));

		VersionRange union = VersionRange.parse("(,2026.1),[2026.4,2027), [2028.1,)");
		assertTrue(union.contains("2025.3.1"));
		assertTrue(union.contains("2026.4.59984"));
		assertTrue(union.contains("2028.1"));
		assertTrue(union.contains("2030.0.0"));
		assertFalse(union.contains("2026.1"));
		assertFalse(union.contains("2026.3.99999"));
		assertFalse(union.contains("2027.0.0"));
		assertFalse(union.contains("2028.0.5"));
	}

	@Test public void whitespaceIsTolerated() {
		VersionRange range = VersionRange.parse("  [ 2026.2 , 2027 ) , [ 2026.4.59984 ]  ");
		assertTrue(range.contains("2026.4.59984"));
		assertTrue(range.contains("2026.2"));
		assertFalse(range.contains("2027"));
	}

	@Test public void invalidExpressionsAreRejected() {
		String[] invalid = { "", "   ", "2026.4", "[2026.4", "2026.4]", "([2026.4,2027])",
				"[2026.4,2027,2028)", "[2026.4,2027]extra", "[2026.4,2027],", ",[2026.4,2027]",
				"[2026.4,2027)(2028,2029)", "(2026.4)", "(2026.4]", "[2026.4)", "[2026.4,2026.3]",
				"(2026.4,2026.4)", "(2026.4,2026.4]", "[2026.4,2026.4)", "(,)", "[,]", "[]",
				"[2026.a,2027)", "[2026..4,2027)", "[-1,2027)", "[2026.4,-1)", "[+2026,2027)",
				"[2026.4,2027", "[99999999999999999999,2028)" };
		for (String expression : invalid) {
			assertThrows(IllegalArgumentException.class, () -> VersionRange.parse(expression),
					"Expected rejection of: " + expression);
		}
		assertThrows(IllegalArgumentException.class, () -> VersionRange.parse(null));
	}

	@Test public void invalidVersionArgumentsAreRejected() {
		VersionRange range = VersionRange.parse("[2026.4,)");
		assertFalse(range.contains(null));
		assertThrows(IllegalArgumentException.class, () -> range.contains("2026.4 EAP"));
		assertThrows(IllegalArgumentException.class, () -> range.contains("2026..4"));
		assertThrows(IllegalArgumentException.class, () -> range.contains(""));
	}

	@Test public void numericRangeIncludesSnapshotsOfItsReleaseLine() {
		VersionRange line = VersionRange.parse("[27,28)");
		assertTrue(line.contains("27.1-snapshot.3"));
		assertTrue(line.contains("27.1.0-snapshot.3"));
		assertTrue(line.contains("27.0.0-snapshot.1"));
		assertTrue(line.contains("27.1.4"));
		assertTrue(line.contains("27.99.0"));
		// the next release line's prerelease belongs to 28, not 27
		assertFalse(line.contains("28.0.0-snapshot.1"));
		assertFalse(line.contains("28.0.0"));
		assertFalse(line.contains("28.1-snapshot.3"));
		assertFalse(line.contains("26.0.0-snapshot.3"));
		assertFalse(line.contains("26.99.99"));
	}

	@Test public void prereleaseOrderingFollowsSemanticVersioning() {
		VersionRange range = VersionRange.parse(
				"[27.1-snapshot.3,27.2)");
		assertTrue(range.contains("27.1-snapshot.3"));
		assertTrue(range.contains("27.1.0-snapshot.3"));
		assertTrue(range.contains("27.1-snapshot.4"));
		assertTrue(range.contains("27.1-snapshot.10"));
		assertTrue(range.contains("27.1-snapshot.9.9"));
		assertFalse(range.contains("27.1-snapshot"));
		assertFalse(range.contains("27.1-snapshot.2"));
		assertTrue(range.contains("27.1.0"));
		assertTrue(range.contains("27.1.5-snapshot.1"));
		assertFalse(range.contains("27.2-snapshot.1"));
		assertFalse(range.contains("27.2"));
		assertFalse(range.contains("27.2.0-snapshot.1"));
		assertFalse(range.contains("27.2.0.1-snapshot.1"));
		assertFalse(range.contains("27.0.99"));

		VersionRange inclusiveUpper = VersionRange.parse("[27.1-snapshot.3,27.1]");
		assertTrue(inclusiveUpper.contains("27.1-snapshot.3"));
		assertTrue(inclusiveUpper.contains("27.1-snapshot.4"));
		assertTrue(inclusiveUpper.contains("27.1"));
		assertFalse(inclusiveUpper.contains("27.1.1-snapshot.1"));
	}

	@Test public void prereleaseBoundsAreRespected() {
		VersionRange range = VersionRange.parse("[27.1-snapshot.3,27.1-snapshot.5)");
		assertTrue(range.contains("27.1-snapshot.3"));
		assertTrue(range.contains("27.1-snapshot.4"));
		assertFalse(range.contains("27.1-snapshot.5"));
		assertFalse(range.contains("27.1"));
		assertFalse(range.contains("27.1-snapshot.2"));

		VersionRange exclusiveLower = VersionRange.parse("(27.1-snapshot.3,27.2)");
		assertFalse(exclusiveLower.contains("27.1-snapshot.3"));
		assertTrue(exclusiveLower.contains("27.1-snapshot.4"));
		assertTrue(exclusiveLower.contains("27.1"));
		// an exclusive numeric upper bound closes the whole bound release line
		assertFalse(VersionRange.parse("(27.1-snapshot.3,27.1)").contains("27.1-snapshot.4"));

		assertThrows(IllegalArgumentException.class,
				() -> VersionRange.parse("[27.1-snapshot.5,27.1-snapshot.3]"));
		assertThrows(IllegalArgumentException.class,
				() -> VersionRange.parse("[27.1-snapshot.3,27.1-snapshot.3)"));
	}

	@Test public void exclusiveNumericBoundExcludesWholePrereleaseLine() {
		VersionRange range = VersionRange.parse("[27.0.2,27.1)");
		assertTrue(range.contains("27.0.2"));
		assertTrue(range.contains("27.0.5-snapshot.1"));
		assertTrue(range.contains("27.0.2-snapshot.1"));
		assertTrue(range.contains("27.0.2-snapshot.99"));
		assertFalse(range.contains("27.1-snapshot.1"));

		VersionRange inclusive = VersionRange.parse("[27.0.2,27.1]");
		assertTrue(inclusive.contains("27.1-snapshot.1"));
		assertFalse(inclusive.contains("27.1.1-snapshot.1"));
	}

	@Test public void exactSnapshotMatchesOnlyThatPrerelease() {
		VersionRange exact = VersionRange.parse("[27.1-snapshot.3]");
		assertTrue(exact.contains("27.1-snapshot.3"));
		assertTrue(exact.contains("27.1-snapshot.03")); // numeric identifiers compare numerically
		assertTrue(exact.contains("27.1.0-snapshot.3"));
		assertFalse(exact.contains("27.1-snapshot.4"));
		assertFalse(exact.contains("27.1-snapshot"));
		assertFalse(exact.contains("27.1.0"));
		assertFalse(exact.contains("27.1.1-snapshot.3"));
	}

	@Test public void prereleaseComparisonEdgeCases() {
		// numeric identifiers are always lower than alphanumeric ones
		assertTrue(VersionRange.parse("[27.1-1,27.1-alpha)").contains("27.1-1"));
		assertFalse(VersionRange.parse("[27.1-alpha,27.1)").contains("27.1-1"));
		assertTrue(VersionRange.parse("[27.1-alpha,27.1.0]").contains("27.1-alpha.1"));
		// shorter prerelease has lower precedence when the common identifiers match
		assertFalse(VersionRange.parse("[27.1-snapshot.3,27.1)").contains("27.1-snapshot"));
		// very large numeric prerelease identifiers do not overflow
		VersionRange huge = VersionRange.parse("[27.1-snapshot.18446744073709551615,27.1-snapshot.18446744073709551616]");
		assertTrue(huge.contains("27.1-snapshot.18446744073709551615"));
		assertTrue(huge.contains("27.1-snapshot.18446744073709551616"));
		assertFalse(huge.contains("27.1-snapshot.18446744073709551614"));
	}

	@Test public void malformedPrereleasesAreRejected() {
		String[] invalid = { "[27.1.0-]", "[27.1.0-snapshot..3]", "[27.1.0-snapshot_3]",
				"[27.1.0+build]", "[27.1.0-+3]", "[-snapshot.3,27.1)", "[27.1.0-snapshot.3.4,27.1-snapshot.3)" };
		VersionRange range = VersionRange.parse("[27,28)");
		assertThrows(IllegalArgumentException.class, () -> range.contains("27.1.0-"));
		assertThrows(IllegalArgumentException.class, () -> range.contains("27.1.0-snapshot..3"));
		assertThrows(IllegalArgumentException.class, () -> range.contains("27.1.0-snapshot_3"));
		assertThrows(IllegalArgumentException.class, () -> range.contains("27.1.0+build"));
		for (String expression : invalid) {
			assertThrows(IllegalArgumentException.class, () -> VersionRange.parse(expression),
					"Expected rejection of: " + expression);
		}
	}

}
