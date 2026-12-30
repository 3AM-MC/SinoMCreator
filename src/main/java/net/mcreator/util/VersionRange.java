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
import java.util.Locale;

/**
 * <p>Parses and evaluates version range expressions, such as
 * <code>[27,28)</code>, <code>[27.1.4]</code>, <code>[27.1-snapshot.3,27.1)</code> or <code>(0,2028)</code>.</p>
 * <p>Ranges follow the Maven interval notation: <code>[</code> / <code>]</code> include the bound and
 * <code>(</code> / <code>)</code> exclude it. A single version in square brackets (<code>[27.1.4]</code>)
 * matches exactly that version. A missing bound leaves the interval open in that direction, e.g. <code>[27.1,)</code>.
 * Multiple ranges can be joined with a top-level comma to form a union, e.g. <code>[27.0,27.1),[27.2,)</code>.</p>
 * <p>Versions are compared like the version identifiers used by Minecraft / Modrinth loaders:
 * both <code>.</code> and <code>-</code> are token separators with the same meaning, and tokens are compared
 * from left to right. A token is any non-empty run of characters other than the two separators; empty tokens
 * (leading/trailing separators or <code>27..1</code>) are rejected. Numeric tokens (all ASCII digits) are
 * compared by numeric value (leading zeros are not significant), so
 * <code>27.1-snapshot.10 &gt; 27.1-snapshot.9</code>. Tokens are ordered by category:
 * <code>dev &lt; snapshot &lt; alpha &lt; beta &lt; pre &lt; rc &lt; number &lt; any other token</code>.
 * So <code>27.1-snapshot.1 &lt; 27.1-snapshot.2 &lt; 27.1.0</code> and
 * <code>27.1-dev.1 &lt; 27.1-snapshot.1 &lt; 27.1-alpha.1 &lt; 27.1-beta.1 &lt; 27.1-pre.1 &lt; 27.1-rc.1 &lt; 27.1.0</code>.
 * Every numeric token, including zero, sorts below any token that is not one of the predefined qualifiers:
 * <code>27.1.0 &lt; 27.1.0-fix</code> and <code>27.2.3.1 &lt; 27.2.3-hotfix.3</code>.
 * Tokens other than the predefined qualifiers are lower-cased and may be arbitrary character combinations
 * (for example <code>hotfix</code>, <code>i_love_linling</code>, <code>forever</code> or <code>+build</code>);
 * they compare alphabetically among themselves.</p>
 * <p>When one side runs out of tokens, the missing tokens are treated as numeric zero, just like a missing
 * component of a version: <code>27.1</code> equals <code>27.1.0</code>, and <code>27.1-snapshot</code> equals
 * <code>27.1-snapshot.0</code> and is below <code>27.1-snapshot.1</code>.</p>
 * <p>Ranges are plain interval comparisons under this ordering: an exclusive upper bound also excludes any
 * prerelease that sorts below it. For example, <code>[27,28)</code> contains <code>28.0.0-snapshot.1</code>,
 * because that version sorts below <code>28</code>. This is not SemVer precedence where the core and
 * prerelease parts are compared separately.</p>
 */
public final class VersionRange {

	private static final BigInteger NUMERIC_RANK = BigInteger.valueOf(6);
	private static final BigInteger OTHER_TOKEN_RANK = BigInteger.valueOf(7);
	private static final String[] QUALIFIERS = { "dev", "snapshot", "alpha", "beta", "pre", "rc" };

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

	/**
	 * Splits a version on both '.' and '-' and classifies every token.
	 * Empty tokens (leading/trailing separators, "27..1", "-snapshot") are rejected; any other
	 * character is allowed inside a token.
	 */
	private static Version parseVersion(String version) {
		if (version.isEmpty()) {
			throw new IllegalArgumentException("Invalid version '" + version + "'");
		}
		List<Token> tokens = new ArrayList<>();
		int start = 0;
		for (int i = 0; i <= version.length(); i++) {
			char c = i < version.length() ? version.charAt(i) : '.';
			if (c == '.' || c == '-') {
				if (i == start) {
					throw new IllegalArgumentException("Invalid version '" + version + "'");
				}
				tokens.add(parseToken(version, version.substring(start, i)));
				start = i + 1;
			}
		}
		return new Version(tokens, version);
	}

	private static Token parseToken(String version, String text) {
		boolean numeric = true;
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c < '0' || c > '9') {
				numeric = false;
				break;
			}
		}
		if (numeric) {
			return Token.number(new BigInteger(text));
		}
		String qualifier = text.toLowerCase(Locale.ROOT);
		for (int i = 0; i < QUALIFIERS.length; i++) {
			if (QUALIFIERS[i].equals(qualifier)) {
				return Token.qualifier(BigInteger.valueOf(i), qualifier);
			}
		}
		// Any other character combination sorts after every numeric token, alphabetically among themselves.
		return Token.qualifier(OTHER_TOKEN_RANK, qualifier);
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
				if (cmp < 0 || (cmp == 0 && !lowerInclusive)) {
					return false;
				}
			}
			if (upper != null) {
				int cmp = version.compareTo(upper);
				if (cmp > 0 || (cmp == 0 && !upperInclusive)) {
					return false;
				}
			}
			return true;
		}

	}

	private static final class Token implements Comparable<Token> {

		/** Token ordering category: predefined qualifiers (0..5) < numbers (6) < any other token (7). */
		private final BigInteger category;
		/** Numeric value, or the lowercase qualifier name. */
		private final String value;
		private final BigInteger number;
		private final boolean numeric;

		private Token(BigInteger category, String value, BigInteger number, boolean numeric) {
			this.category = category;
			this.value = value;
			this.number = number;
			this.numeric = numeric;
		}

		private static Token number(BigInteger value) {
			return new Token(NUMERIC_RANK, null, value, true);
		}

		private static Token qualifier(BigInteger category, String value) {
			return new Token(category, value, null, false);
		}

		private static Token missing() {
			// A version that ends early continues as numeric zeros ("0").
			return number(BigInteger.ZERO);
		}

		@Override public int compareTo(Token other) {
			int cmp = category.compareTo(other.category);
			if (cmp != 0) {
				return cmp;
			}
			return numeric ? number.compareTo(other.number) : value.compareTo(other.value);
		}

	}

	private static final class Version implements Comparable<Version> {

		private final List<Token> tokens;
		@SuppressWarnings("unused") private final String text;

		private Version(List<Token> tokens, String text) {
			this.tokens = tokens;
			this.text = text;
		}

		@Override public int compareTo(Version other) {
			int length = Math.max(tokens.size(), other.tokens.size());
			for (int i = 0; i < length; i++) {
				Token first = i < tokens.size() ? tokens.get(i) : Token.missing();
				Token second = i < other.tokens.size() ? other.tokens.get(i) : Token.missing();
				int cmp = first.compareTo(second);
				if (cmp != 0) {
					return cmp;
				}
			}
			return 0;
		}

		@Override public String toString() {
			return text;
		}

	}

}
