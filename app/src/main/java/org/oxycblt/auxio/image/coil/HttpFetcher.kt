/*
 * Copyright (c) 2026 Auxio Project
 * HttpFetcher.kt is part of Auxio.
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
 
package org.oxycblt.auxio.image.coil

import android.net.Uri
import coil3.ImageLoader
import coil3.decode.DataSource
import coil3.decode.ImageSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import coil3.key.Keyer as CoilKeyer
import coil3.request.Options
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.Buffer
import okio.FileSystem

/** Fetches remote cover images over HTTP(S). */
class HttpFetcher private constructor(private val url: String) : Fetcher {
    override suspend fun fetch(): FetchResult? =
        withContext(Dispatchers.IO) {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 10000
                connection.readTimeout = 15000
                connection.instanceFollowRedirects = true
                if (connection.responseCode !in 200..299) return@withContext null
                val bytes = connection.inputStream.use { it.readBytes() }
                SourceFetchResult(
                    source = ImageSource(Buffer().write(bytes), FileSystem.SYSTEM, null),
                    mimeType = connection.contentType?.substringBefore(';'),
                    dataSource = DataSource.NETWORK,
                )
            } catch (_: IOException) {
                null
            } finally {
                connection.disconnect()
            }
        }

    class Factory @Inject constructor() : Fetcher.Factory<String> {
        override fun create(data: String, options: Options, imageLoader: ImageLoader): Fetcher? {
            val scheme = Uri.parse(data).scheme?.lowercase()
            return if (scheme == "http" || scheme == "https") HttpFetcher(data) else null
        }
    }

    class Keyer @Inject constructor() : CoilKeyer<String> {
        override fun key(data: String, options: Options) = data
    }
}
