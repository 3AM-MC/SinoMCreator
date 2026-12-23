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

package net.mcreator.io.net.api;

import net.mcreator.io.net.api.update.UpdateInfo;
import net.mcreator.ui.MCreatorApplication;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

/**
 * Compatibility facade for the upstream MCreator website API in 3AM·SinoMCreator.
 * <p>The upstream repository/update, news and mod-of-the-week feeds are intentionally disabled because this
 * distribution has no replacement server. Initialization returns immediately, no async work is scheduled, and no
 * request is constructed or sent.</p>
 */
public class MCreatorNetWebAPI implements IWebAPI {

	private static final Logger LOG = LogManager.getLogger("Website API");

	@Override public boolean initAPI() {
		LOG.info("Upstream repository, news and MOTW services are disabled in 3AM·SinoMCreator.");
		return false;
	}

	@Override @Nullable public UpdateInfo getUpdateInfo() {
		return null;
	}

	@Override public String getSearchURL(String searchTerm) {
		// Only generates a URL for an explicit user action; this method never performs a request.
		return MCreatorApplication.SERVER_DOMAIN + "/search/content?keys=" + searchTerm.replace(' ', '+');
	}

	@Override public void getWebsiteNews(CompletableFuture<String[]> data) {
		if (data != null)
			data.complete(null);
	}

	/**
	 * No mod-of-the-week data is fetched or available in this distribution.
	 * Completing synchronously prevents callers from waiting on a feed that does not exist locally.
	 */
	@Override public void getModOfTheWeekData(CompletableFuture<String[]> data) {
		if (data != null)
			data.complete(null);
	}

}
