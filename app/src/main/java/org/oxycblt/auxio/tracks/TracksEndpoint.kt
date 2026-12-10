/*
 * Copyright (c) 2026 Auxio Project
 * TracksEndpoint.kt is part of Auxio.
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
 
package org.oxycblt.auxio.tracks

import android.content.Context
import androidx.preference.PreferenceManager
import java.net.URI
import java.net.URISyntaxException
import org.oxycblt.auxio.BuildConfig

internal object TracksEndpoint {
    const val KEY = "debug_tracks_base_url"

    fun current(context: Context): String {
        if (BuildConfig.DEBUG) {
            val saved = PreferenceManager.getDefaultSharedPreferences(context).getString(KEY, null)
            if (!saved.isNullOrBlank() && isValid(saved)) return saved.trim().trimEnd('/')
        }
        return BuildConfig.TRACKS_BASE_URL.trimEnd('/')
    }

    fun isValid(value: String): Boolean =
        try {
            val uri = URI(value.trim())
            uri.scheme?.lowercase() in setOf("http", "https") &&
                !uri.host.isNullOrBlank() &&
                uri.port != 0 &&
                uri.port <= 65535 &&
                uri.rawUserInfo == null &&
                uri.rawQuery == null &&
                uri.rawFragment == null
        } catch (_: URISyntaxException) {
            false
        }
}
