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

package net.mcreator.io.net.analytics;

import javax.annotation.Nullable;

/**
 * Privacy-hardened compatibility facade for 3AM·SinoMCreator.
 * <p>Telemetry is permanently disabled: no endpoint, request executor, request payload, or POST code is retained.
 * The public methods stay as no-ops so existing plugins linking against this class still work.</p>
 */
public class GoogleAnalytics {

	/**
	 * Kept for source compatibility only. Changing this flag cannot enable any collection because this build contains
	 * no analytics transport.
	 */
	public static boolean ANALYTICS_ENABLED = false;

	public GoogleAnalytics(DeviceInfo deviceInfo) {
	}

	public void trackPageSync(String page) {
	}

	public void trackPageSync(String page, @Nullable String generator) {
	}

	public void trackPage(String page) {
	}

	public void trackPage(String page, @Nullable String generator) {
	}

	public void trackEvent(String name, String context) {
	}

	public void trackEvent(String name, @Nullable String context, @Nullable String generator) {
	}

}
