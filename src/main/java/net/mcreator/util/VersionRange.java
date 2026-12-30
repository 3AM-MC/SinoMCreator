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

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <p>Parses and evaluates version range expressions, such as
 * <code>[27,28)</code>, <code>[27.1.4]</code>, <code>[27.1-snapshot.3,27.1)</code> or <code>(0,2028)</code>.</p>
 * <p>Ranges follow the Maven interval notation: <code>[</code> / <code>]</code> include the bound and
 * <code>(</code> / <code>)</code> exclude it. A single version in square brackets (<code>[27.1.4]</code>)
 * matches exactly that version. A missing bound leaves the interval open in that direction, e.g. <code>[27.1,)</code>.
 * Multiple ranges can be joined with a top-level comma to form a union, e.g. <code>[27.0,27.1),[27.2,)</code>.</p>
 * <p>Version numbers use <code>major.minor.patch</code> (for example <code>27.1.4</code>), with an optional
 * prerelease suffix (for example <code>27.1-snapshot.3</code>, whose patch component is zero).
 * Numeric components are compared as numbers with missing patch/minor components treated as zero.
 * Prerelease identifiers are compared numeric-first according to Semantic Versioning precedence:
 * <code>27.1-snapshot.3 &lt; 27.1-snapshot.4 &lt; 27.1.0</code>.</p>
 * <p>For convenience when a range selects a whole release line, a numeric release bound also covers the
 * prereleases of that same version: <code>[27,28)</code> contains <code>27.1-snapshot.3</code> while
 * <code>28.0.0-snapshot.1</code> belongs to the next line and is excluded. An exclusive bound excludes the
 * whole bound version (for example <code>(27.1,27.2)</code> does not contain <code>27.1-snapshot.3</code>).
 * Exact ranges still require full version equality including the prerelease suffix.</p>
 */
public final class VersionRange {

	private final String expression;
	private final List<Interval> intervals;

	private VersionRange(String expression, List<Interval> intervals) {
		this.expression = expression;
		this.intervals = intervals;
	}

	/**
	 * Parses a version range expression.
	 *
	 * @param expression the range expression, not null
	 * @return the parsed range
	 * @throws IllegalArgumentException when the expression is not a valid version range
	 */
	public static VersionRange parse(@Nonnull String expression) {
		if (expression == null) {
			throw new IllegalArgumentException("Version range is null");
		}
		String trimmed = expression.trim();
		if (trimmed.isEmpty()) {
			throw new IllegalArgumentException("Version range is empty");
		}

		List<Interval> intervals = new ArrayList<>();
		int pos = 0;
		int length = trimmed.length();
		while (pos < length) {
			pos = skipWhitespace(trimmed, pos);
			char open = trimmed.charAt(pos);
			if (open != '[' && open != '(') {
				throw new IllegalArgumentException("Version range must start with '[' or '(' at position " + pos);
			}

			int close = -1;
			for (int i = pos + 1; i < length; i++) {
				char c = trimmed.charAt(i);
				if (c == ']' || c == ')') {
					close = i;
					break;
				}
				if (c == '[' || c == '(') {
					throw new IllegalArgumentException(
							"Unexpected '" + c + "' inside version range at position " + i);
				}
			}
			if (close < 0) {
				throw new IllegalArgumentException("Version range is not closed starting at position " + pos);
			}

			intervals.add(parseInterval(trimmed.substring(pos + 1, close), open, trimmed.charAt(close)));

			pos = skipWhitespace(trimmed, close + 1);
			if (pos < length) {
				if (trimmed.charAt(pos) != ',') {
					throw new IllegalArgumentException("Expected ',' between version ranges at position " + pos);
				}
				pos = skipWhitespace(trimmed, pos + 1);
				if (pos >= length) {
					throw new IllegalArgumentException("Trailing ',' in version range");
				}
			}
		}

		return new VersionRange(trimmed, Collections.unmodifiableList(intervals));
	}

	private static Interval parseInterval(String rawBody, char open, char close) {
		String body = rawBody.trim();
		int comma = body.indexOf(',');
		if (comma < 0) {
			// [version] is the only valid single-value form
			if (open != '[' || close != ']' || body.isEmpty()) {
				throw new IllegalArgumentException(
						"Exact version must use [version], got " + open + body + close);
			}
			Version version = parseVersion(body);
			return new Interval(version, true, version, true, true);
		}
		if (body.indexOf(',', comma + 1) >= 0) {
			throw new IllegalArgumentException("Too many ',' in version range " + open + body + close);
		}

		String lowerText = body.substring(0, comma).trim();
		String upperText = body.substring(comma + 1).trim();
		Version lower = lowerText.isEmpty() ? null : parseVersion(lowerText);
		Version upper = upperText.isEmpty() ? null : parseVersion(upperText);
		if (lower == null && upper == null) {
			throw new IllegalArgumentException("Version range must specify at least one bound");
		}

		boolean lowerInclusive = open == '[';
		boolean upperInclusive = close == ']';
		if (lower != null && upper != null) {
			int cmp = lower.compareTo(upper);
			if (cmp > 0) {
				throw new IllegalArgumentException(
						"Lower bound is greater than upper bound in version range " + open + body + close);
			}
			if (cmp == 0 && !(lowerInclusive && upperInclusive)) {
				throw new IllegalArgumentException("Version range " + open + body + close + " never matches a version");
			}
		}

		return new Interval(lower, lowerInclusive, upper, upperInclusive, false);
	}

	private static Version parseVersion(String version) {
		int separator = version.indexOf('-');
		String core = separator < 0 ? version : version.substring(0, separator);
		String prerelease = separator < 0 ? null : version.substring(separator + 1);
		String[] parts = core.split("\\.", -1);
		long[] result = new long[parts.length];
		for (int i = 0; i < parts.length; i++) {
			String part = parts[i];
			if (part.isEmpty()) {
				throw new IllegalArgumentException("Invalid version '" + version + "'");
			}
			for (int j = 0; j < part.length(); j++) {
				char c = part.charAt(j);
				if (c < '0' || c > '9') {
					throw new IllegalArgumentException("Invalid version '" + version + "'");
				}
			}
			try {
				result[i] = Long.parseLong(part);
			} catch (NumberFormatException e) {
				throw new IllegalArgumentException("Invalid version '" + version + "'");
			}
		}
		List<String> identifiers = new ArrayList<>();
		if (prerelease != null) {
			if (prerelease.isEmpty()) {
				throw new IllegalArgumentException("Invalid version '" + version + "'");
			}
			for (String identifier : prerelease.split("\\.", -1)) {
				if (identifier.isEmpty()) {
					throw new IllegalArgumentException("Invalid version '" + version + "'");
				}
				for (int j = 0; j < identifier.length(); j++) {
					char c = identifier.charAt(j);
					if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
							|| c == '-')) {
						throw new IllegalArgumentException("Invalid version '" + version + "'");
					}
				}
				identifiers.add(identifier);
			}
		}
		return new Version(result, identifiers, version);
	}

	private static int compareCore(long[] first, long[] second) {
		int length = Math.max(first.length, second.length);
		for (int i = 0; i < length; i++) {
			long a = i < first.length ? first[i] : 0L;
			long b = i < second.length ? second[i] : 0L;
			if (a != b) {
				return Long.compare(a, b);
			}
		}
		return 0;
	}

	private static boolean isNumeric(String identifier) {
		for (int i = 0; i < identifier.length(); i++) {
			char c = identifier.charAt(i);
			if (c < '0' || c > '9') {
				return false;
			}
		}
		return true;
	}

	private static int skipWhitespace(String value, int pos) {
		while (pos < value.length() && Character.isWhitespace(value.charAt(pos))) {
			pos++;
		}
		return pos;
	}

	/**
	 * @param version the version to test, e.g. 27.1.4 or 27.1-snapshot.3
	 * @return true when the version is contained in this range expression
	 * @throws IllegalArgumentException when the version is not a valid version number
	 */
	public boolean contains(@Nullable String version) {
		if (version == null) {
			return false;
		}
		Version parsed = parseVersion(version.trim());
		for (Interval interval : intervals) {
			if (interval.contains(parsed)) {
				return true;
			}
		}
		return false;
	}

	@Override public String toString() {
		return expression;
	}

	private static final class Interval {

		@Nullable private final Version lower;
		private final boolean lowerInclusive;
		@Nullable private final Version upper;
		private final boolean upperInclusive;
		private final boolean exact;

		private Interval(@Nullable Version lower, boolean lowerInclusive, @Nullable Version upper,
				boolean upperInclusive, boolean exact) {
			this.lower = lower;
			this.lowerInclusive = lowerInclusive;
			this.upper = upper;
			this.upperInclusive = upperInclusive;
			this.exact = exact;
		}

		private boolean contains(Version version) {
			if (exact) {
				return version.compareTo(lower) == 0;
			}
			if (lower != null) {
				int cmp = version.compareTo(lower);
				if (cmp < 0 && !(lowerInclusive && lower.isRelease() && version.isPrerelease()
						&& version.coreEquals(lower))) {
					return false;
				}
				if (cmp == 0 && !lowerInclusive) {
					return false;
				}
			}
			if (upper != null) {
				int cmp = version.compareTo(upper);
				if (cmp > 0 || (cmp == 0 && !upperInclusive)) {
					return false;
				}
				if (cmp < 0 && !upperInclusive && upper.isRelease() && version.isPrerelease()
						&& version.coreEquals(upper)) {
					return false;
				}
			}
			return true;
		}

	}

	private static final class Version implements Comparable<Version> {

		private final long[] core;
		private final List<String> prerelease;
		@SuppressWarnings("unused") private final String text;

		private Version(long[] core, List<String> prerelease, String text) {
			this.core = core;
			this.prerelease = prerelease;
			this.text = text;
		}

		private boolean isRelease() {
			return prerelease.isEmpty();
		}

		private boolean isPrerelease() {
			return !prerelease.isEmpty();
		}

		private boolean coreEquals(Version other) {
			return compareCore(core, other.core) == 0;
		}

		@Override public int compareTo(Version other) {
			int coreComparison = compareCore(core, other.core);
			if (coreComparison != 0) {
				return coreComparison;
			}
			if (prerelease.isEmpty() || other.prerelease.isEmpty()) {
				return Boolean.compare(prerelease.isEmpty(), other.prerelease.isEmpty());
			}
			int length = Math.min(prerelease.size(), other.prerelease.size());
			for (int i = 0; i < length; i++) {
				String first = prerelease.get(i);
				String second = other.prerelease.get(i);
				boolean firstNumeric = isNumeric(first);
				boolean secondNumeric = isNumeric(second);
				if (firstNumeric && secondNumeric) {
					int cmp = new BigInteger(first).compareTo(new BigInteger(second));
					if (cmp != 0) {
						return cmp;
					}
				} else if (firstNumeric != secondNumeric) {
					return firstNumeric ? -1 : 1;
				} else {
					int cmp = first.compareTo(second);
					if (cmp != 0) {
						return cmp;
					}
				}
			}
			return Integer.compare(prerelease.size(), other.prerelease.size());
		}

		@Override public String toString() {
			return text;
		}

	}

}
