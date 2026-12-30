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

	private static void assertLess(String lower, String higher) {
		VersionRange range = VersionRange.parse("[" + lower + "," + higher + ")");
		assertTrue(range.contains(lower), lower + " should be included at the lower bound of " + range);
		assertFalse(range.contains(higher), higher + " should be excluded at the upper bound of " + range);
		assertThrows(IllegalArgumentException.class, () -> VersionRange.parse("[" + higher + "," + lower + "]"),
				higher + " should sort after " + lower);
	}

	private static void assertEquivalent(String first, String second) {
		assertTrue(VersionRange.parse("[" + first + "]").contains(second), first + " should equal " + second);
		assertTrue(VersionRange.parse("[" + second + "]").contains(first), second + " should equal " + first);
	}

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
				"[2026..4,2027)", "[-1,2027)", "[2026.4,-1)", "[+2026,2027)", "[2026.4,2027",
				"[27.1.0-rc.1,27.1-rc.1)", "[27.1-alpha,27.1-dev)", "[27.1,27.1-snapshot.1]" };
		for (String expression : invalid) {
			assertThrows(IllegalArgumentException.class, () -> VersionRange.parse(expression),
					"Expected rejection of: " + expression);
		}
		assertThrows(IllegalArgumentException.class, () -> VersionRange.parse(null));
	}

	@Test public void invalidVersionArgumentsAreRejected() {
		VersionRange range = VersionRange.parse("[2026.4,)");
		assertFalse(range.contains(null));
		assertThrows(IllegalArgumentException.class, () -> range.contains("2026.4..EAP"));
		assertThrows(IllegalArgumentException.class, () -> range.contains("2026..4"));
		assertThrows(IllegalArgumentException.class, () -> range.contains(""));
	}

	@Test public void qualifierOrderFollowsMinecraftLoaderRules() {
		// dev < snapshot < alpha < beta < pre < rc < numeric < any other token
		assertLess("27.1-dev.1", "27.1-snapshot.1");
		assertLess("27.1-snapshot.1", "27.1-alpha.1");
		assertLess("27.1-alpha.1", "27.1-beta.1");
		assertLess("27.1-beta.1", "27.1-pre.1");
		assertLess("27.1-pre.1", "27.1-rc.1");
		assertLess("27.1-rc.1", "27.1.0");
		assertLess("27.1-rc.999999", "27.1.0"); // even a large qualifier sequence stays below numeric zero
		assertLess("27.1-rc.1", "27.1-0.0");
		assertLess("27.1-alpha", "27.1.0.1-snapshot.1");
		// numeric tokens are compared by value, not as strings
		assertLess("27.1-snapshot.2", "27.1-snapshot.10");
		assertLess("27.1-snapshot.9", "27.1-snapshot.10");
		assertLess("27.1-snapshot.10", "27.1-snapshot.100");
		// the first differing token decides, regardless of what follows
		assertLess("27.1-snapshot.999", "27.1-alpha.1");
		assertLess("27.1-beta.1", "27.1-pre.999.999");
		assertLess("27.1-rc.1", "27.1-0-snapshot.999");
		// a numeric token sorts above a qualifier in any position
		assertLess("27.1-snapshot.alpha", "27.1-snapshot.2");
		assertLess("27.1-alpha.1", "27.1-0");
	}

	@Test public void dotAndHyphenAreEquivalentSeparators() {
		assertEquivalent("27.1-snapshot.3", "27-1-snapshot-3");
		assertEquivalent("27.1-snapshot.3", "27.1-snapshot.3.0");
		assertEquivalent("27.1", "27-1");
		assertEquivalent("27.1", "27-1-0-0");
		assertLess("27.1-snapshot.3", "27.1-alpha.3");
		// tokens are compared in sequence: the numeric zero before "snapshot" outranks the qualifier
		assertLess("27.1-snapshot.3", "27.1.0-snapshot.3");
		assertFalse(VersionRange.parse("[27.1-snapshot.3]").contains("27.1.0-snapshot.3"));
		assertTrue(VersionRange.parse("[27.1-snapshot.3,27.1.0)").contains("27.1.0-snapshot.3"));
	}

	@Test public void missingTokensAreTreatedAsNumericZero() {
		assertEquivalent("27.1", "27.1.0");
		assertEquivalent("27.1", "27.1.0.0");
		assertEquivalent("27.1-rc", "27.1-rc.0");
		assertEquivalent("27.1-snapshot", "27.1-snapshot.0");
		assertEquivalent("27.1-snapshot.001", "27.1-snapshot.1");
		assertLess("27.1-snapshot", "27.1-snapshot.1");
		assertLess("27.1-snapshot.0", "27.1-snapshot.1");
		assertLess("27.1-snapshot.1", "27.1-snapshot.1.0.1");
		assertLess("27.1-snapshot.1", "27.1.0");
		assertLess("27.1-0", "27.1.1-snapshot.1");
		assertLess("27.1.1-snapshot.1", "27.1.1");
		assertLess("26.999", "27");
		// numeric zeros outrank trailing qualifiers on the shorter side
		assertLess("27-snapshot.999", "27");
		assertLess("27.1-snapshot.999", "27.1.0");
	}

	@Test public void caseInsensitiveAndUnknownQualifiers() {
		assertEquivalent("27.1-SNAPSHOT.3", "27.1-snapshot.3");
		assertEquivalent("27.1-Beta.2", "27.1-beta.2");
		assertLess("27.1-Snapshot.2", "27.1-ALPHA.1");
		// every numeric token sorts above rc and below any other character combination
		assertLess("27.1-rc.99", "27.1-eap.1");
		assertLess("27.1-eap.9", "27.1-ga.1");
		assertLess("27.1-ga.1", "27.1-hotfix.1");
		assertLess("27.1-rc.99", "27.1.0");
		assertLess("27.1-0.999", "27.1-eap.1");
		assertLess("27.1-rc.999999", "27.1-eap.0");
		assertEquivalent("27.1-EAP.1", "27.1-eap.1");
		assertEquivalent("27.1-HotFix.01", "27.1-hotfix.1");
	}

	@Test public void arbitraryCharacterCombinationsAreSupported() {
		// tokens may be any non-empty character combination other than the separators '.' and '-'
		assertLess("27.2.3", "27.2.3-hotfix.3");
		assertLess("27.2.3.1", "27.2.3-hotfix.3");
		assertLess("27.2.3-hotfix.2", "27.2.3-hotfix.3");
		assertLess("27.2.3-hotfix.3", "27.2.3-hotfix.10");
		assertEquivalent("27.2.3-hotfix.3", "27.2.3-hotfix.3.0");
		assertLess("27.2.3-hotfix.3", "27.2.3-hotfix.3-final");
		assertLess("27.2.3-hotfix.3-final", "27.2.3-hotfix.3-final.1");
		assertLess("27.2.3-ga.1", "27.2.3-hotfix.3"); // alphabetical among other tokens: ga < hotfix

		// underscores and arbitrary words, e.g. 27.i_love_linling.3-forever.666
		assertLess("27.9.9", "27.i_love_linling.3-forever.666");
		assertLess("27.2.3-hotfix.3", "27.i_love_linling.3-forever.666"); // 2 < i_love_linling at the second token
		assertLess("27.i_love_linling.3-forever.665.zzz", "27.i_love_linling.3-forever.666");
		assertLess("27.i_love_linling.3-forever.666", "27.i_love_linling.3-forever.667");
		assertLess("27.i_love_linling.3-forever.666", "27.i_love_linling.3-forever.666.hotfix");
		assertEquivalent("27.I_LOVE_LINLING.3-FOREVER.666", "27.i_love_linling.3-forever.666");
		assertTrue(VersionRange.parse("[27.i_love_linling.3-forever.666]").contains("27-i_love_linling-3-forever-666"));

		// symbols and mixed alphanumerics are ordinary token characters
		assertLess("27.1.0", "27.1.0-snapshot_3");
		assertEquivalent("27.1-0+build.5", "27.1-0+BUILD.05");
		assertLess("27.1-0+build.5", "27.1-0+build.6");
		assertTrue(VersionRange.parse("[27.1.0-rc.1,27.2)").contains("27.1.0-hotfix_2"));

		// other tokens sort above the numeric zero that fills missing positions
		assertFalse(VersionRange.parse("[27,28)").contains("28-hotfix.1"));
		assertTrue(VersionRange.parse("[27,28)").contains("28-rc.1"));
	}

	@Test public void numericRangeIsPlainIntervalComparison() {
		VersionRange line = VersionRange.parse("[27,28)");
		assertTrue(line.contains("27"));
		assertTrue(line.contains("27.0"));
		assertTrue(line.contains("27.1-snapshot.3"));
		assertTrue(line.contains("27.1.0-snapshot.3"));
		assertTrue(line.contains("27.1-0"));
		assertTrue(line.contains("27.99.0"));
		// snapshots sort below their release number, so 28's prereleases are still below 28
		assertTrue(line.contains("28.0.0-snapshot.1"));
		assertTrue(line.contains("28-snapshot.1"));
		assertFalse(line.contains("28"));
		assertFalse(line.contains("28.0.0"));
		assertTrue(line.contains("28.0.0-snapshot.1.1")); // still sorts below 28
		assertFalse(line.contains("28.0.0.1-snapshot.1"));
		assertFalse(line.contains("28.1-snapshot.3"));
		assertFalse(line.contains("28-0"));
		assertFalse(line.contains("29"));
		assertFalse(line.contains("26.99.99"));
		assertFalse(line.contains("26.99.99-snapshot.1"));
	}

	@Test public void exclusiveNumericUpperExcludesVersionsSortingAboveIt() {
		VersionRange range = VersionRange.parse("[27.0.2,27.1)");
		assertTrue(range.contains("27.0.2"));
		assertTrue(range.contains("27.0.3"));
		assertTrue(range.contains("27.0.5-snapshot.1"));
		assertTrue(range.contains("27.0.3-rc.1"));
		assertTrue(range.contains("27.0.9-dev.9"));
		// a prerelease sorts below the release with the same leading tokens
		assertFalse(range.contains("27.0.2-snapshot.1"));
		assertFalse(range.contains("27.0.2-rc.99"));
		assertFalse(range.contains("27.0.1"));
		// 27.1-snapshot.1 < 27.1, so it lies inside the open upper bound
		assertTrue(range.contains("27.1-snapshot.1"));
		assertTrue(range.contains("27.1-rc.1"));
		assertTrue(range.contains("27.1-snapshot.0"));
		assertFalse(range.contains("27.1-0-0")); // trailing zeros equal 27.1, the exclusive upper bound
		assertFalse(range.contains("27.1"));
		assertFalse(range.contains("27.1.0.0"));
		assertTrue(range.contains("27.1.0.0-snapshot.1"));
		assertFalse(range.contains("27.1.0.0.1-snapshot.1"));

		VersionRange inclusive = VersionRange.parse("[27.0.2,27.1]");
		assertTrue(inclusive.contains("27.1-snapshot.1"));
		assertTrue(inclusive.contains("27.1"));
		assertTrue(inclusive.contains("27.1.0.0"));
		assertFalse(inclusive.contains("27.1.1-snapshot.1"));
	}

	@Test public void prereleaseRangeBoundsAreRespected() {
		VersionRange range = VersionRange.parse("[27.1-snapshot.3,27.1-snapshot.5)");
		assertTrue(range.contains("27.1-snapshot.3"));
		assertTrue(range.contains("27.1-snapshot.4"));
		assertTrue(range.contains("27.1-snapshot.3.1"));
		assertFalse(range.contains("27.1-snapshot.5"));
		assertFalse(range.contains("27.1-snapshot.2"));
		assertFalse(range.contains("27.1-snapshot"));
		assertFalse(range.contains("27.1"));

		VersionRange lowerExcluded = VersionRange.parse("(27.1-snapshot.3,27.2)");
		assertFalse(lowerExcluded.contains("27.1-snapshot.3"));
		assertTrue(lowerExcluded.contains("27.1-snapshot.4"));
		assertTrue(lowerExcluded.contains("27.1.0"));
		assertTrue(lowerExcluded.contains("27.1.0-snapshot.1"));
		assertTrue(lowerExcluded.contains("27.1.5-snapshot.1"));
		assertTrue(lowerExcluded.contains("27.2-rc.1")); // still below the exclusive bound 27.2
		assertTrue(lowerExcluded.contains("27.2.0-snapshot.1"));
		assertFalse(lowerExcluded.contains("27.2"));
		assertFalse(lowerExcluded.contains("27.2.0.1-snapshot.1"));
		assertFalse(lowerExcluded.contains("27.0.99"));

		VersionRange upperInclusive = VersionRange.parse("[27.1-snapshot.3,27.1]");
		assertTrue(upperInclusive.contains("27.1-snapshot.3"));
		assertTrue(upperInclusive.contains("27.1-snapshot.4"));
		assertTrue(upperInclusive.contains("27.1"));
		assertTrue(upperInclusive.contains("27.1.0"));
		assertTrue(upperInclusive.contains("27.1.0-snapshot.1"));
		assertFalse(upperInclusive.contains("27.1.1-snapshot.1"));

		assertThrows(IllegalArgumentException.class,
				() -> VersionRange.parse("[27.1-snapshot.5,27.1-snapshot.3]"));
		assertThrows(IllegalArgumentException.class,
				() -> VersionRange.parse("[27.1-snapshot.3,27.1-snapshot.3)"));
	}

	@Test public void exactSnapshotMatchesOnlyEquivalentTokenSequence() {
		VersionRange exact = VersionRange.parse("[27.1-snapshot.3]");
		assertTrue(exact.contains("27.1-snapshot.3"));
		assertTrue(exact.contains("27.1-snapshot.03")); // numeric tokens compare numerically
		assertTrue(exact.contains("27-1-snapshot-3"));
		assertTrue(exact.contains("27.1-snapshot.3.0"));
		assertFalse(exact.contains("27.1-snapshot.4"));
		assertFalse(exact.contains("27.1-snapshot"));
		assertFalse(exact.contains("27.1.0"));
		assertFalse(exact.contains("27.1.1-snapshot.3"));
		// the leading tokens differ: [27, 1, 0, snapshot, 3] is not [27, 1, snapshot, 3]
		assertFalse(exact.contains("27.1.0-snapshot.3"));
		assertFalse(exact.contains("27.1.0-snapshot.3.0"));

		VersionRange release = VersionRange.parse("[27.1.0]");
		assertTrue(release.contains("27.1"));
		assertTrue(release.contains("27-1"));
		assertTrue(release.contains("27.1.0.0"));
		assertTrue(release.contains("27.1-0")); // '-' is a separator, so this is [27, 1, 0]
		assertFalse(release.contains("27.1-snapshot"));
		assertFalse(release.contains("27.1.0-snapshot.1"));
	}

	@Test public void largeNumericTokensDoNotOverflow() {
		VersionRange huge = VersionRange.parse(
				"[27.1-snapshot.18446744073709551615,27.1-snapshot.18446744073709551616]");
		assertTrue(huge.contains("27.1-snapshot.18446744073709551615"));
		assertTrue(huge.contains("27.1-snapshot.18446744073709551616"));
		assertFalse(huge.contains("27.1-snapshot.18446744073709551614"));
		assertLess("27.1-snapshot.18446744073709551615", "27.1-snapshot.18446744073709551616");
		assertLess("27-snapshot.9999999999999999999999999999999999999999", "27.0");
	}

	@Test public void malformedVersionsAreRejected() {
		String[] invalidExpressions = { "[27.1.0-]", "[27.1.0-snapshot..3]",
				"[-snapshot.3,27.1)", "[27.1.0-snapshot.3.4,27.1-snapshot.3)",
				"[27.1.0--snapshot,27.2)", "[27.1.0-.snapshot,27.2)", "[.27.1,27.2)", "[27.1.,27.2)",
				"[27.1-rc.1,27.1-rc.1)" };
		for (String expression : invalidExpressions) {
			assertThrows(IllegalArgumentException.class, () -> VersionRange.parse(expression),
					"Expected rejection of: " + expression);
		}
		VersionRange range = VersionRange.parse("[27,28)");
		String[] invalidVersions = { "27.1.0-", "27.1.0-snapshot..3",
				"27.1.0--snapshot", "27.1.0-.snapshot", ".27.1", "27.1.", "-27.1", "27.1-rc.1-",
				".", "-", "--" };
		for (String version : invalidVersions) {
			assertThrows(IllegalArgumentException.class, () -> range.contains(version),
					"Expected rejection of: " + version);
		}
	}

}
