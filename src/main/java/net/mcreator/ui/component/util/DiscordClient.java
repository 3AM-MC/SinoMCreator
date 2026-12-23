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

package net.mcreator.ui.component.util;

import java.io.Closeable;

/**
 * Privacy-hardened compatibility facade for 3AM·SinoMCreator.
 * <p>Discord Rich Presence is permanently disabled without loading the native library, creating a Timer/thread or
 * calling Discord RPC. No lifecycle method can fail when the client was never initialized.</p>
 */
public class DiscordClient implements Closeable {

	public DiscordClient() {
	}

	public void updatePresence(String state, String details) {
	}

	public void updatePresence(String state, String details, String smallImage) {
	}

	@Override public void close() {
	}

}
