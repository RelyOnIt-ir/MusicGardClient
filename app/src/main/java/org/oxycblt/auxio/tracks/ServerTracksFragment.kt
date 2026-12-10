/*
 * Copyright (c) 2026 Auxio Project
 * ServerTracksFragment.kt is part of Auxio.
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
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import dagger.hilt.android.AndroidEntryPoint
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.oxycblt.auxio.R
import org.oxycblt.auxio.databinding.FragmentServerTracksBinding
import org.oxycblt.auxio.image.CoverView

private const val PAGE_SIZE = 50
private const val OFFSET_KEY = "offset"

@AndroidEntryPoint
class ServerTracksFragment : Fragment(R.layout.fragment_server_tracks) {
    private var offset = 0

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentServerTracksBinding.bind(view)
        offset = savedInstanceState?.getInt(OFFSET_KEY) ?: offset
        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.previous.setOnClickListener { load(binding, offset - PAGE_SIZE) }
        binding.next.setOnClickListener { load(binding, offset + PAGE_SIZE) }
        binding.retry.setOnClickListener { load(binding, offset) }
        load(binding, offset)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(OFFSET_KEY, offset)
    }

    private fun load(binding: FragmentServerTracksBinding, newOffset: Int) {
        offset = newOffset
        binding.page.text = getString(R.string.server_tracks_page, offset / PAGE_SIZE + 1)
        binding.loading.isVisible = true
        binding.tracks.isVisible = false
        binding.message.isVisible = false
        binding.retry.isVisible = false
        binding.previous.isEnabled = false
        binding.next.isEnabled = false

        val baseUrl = TracksEndpoint.current(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            val rows =
                try {
                    withContext(Dispatchers.IO) { fetchTracks(baseUrl, newOffset) }
                } catch (_: IOException) {
                    null
                } catch (_: JSONException) {
                    null
                }
            binding.loading.isVisible = false
            binding.previous.isEnabled = newOffset > 0
            if (rows.isNullOrEmpty()) {
                binding.message.setText(
                    if (rows == null) R.string.server_tracks_error
                    else R.string.server_tracks_empty,
                )
                binding.message.isVisible = true
                binding.retry.isVisible = rows == null
                return@launch
            }
            binding.tracks.adapter = ServerTrackAdapter(requireContext(), rows.take(PAGE_SIZE))
            binding.tracks.isVisible = true
            binding.next.isEnabled = rows.size > PAGE_SIZE
        }
    }
}

private class ServerTrackAdapter(
    private val context: Context,
    private val tracks: List<ServerTrack>,
) : BaseAdapter() {
    override fun getCount() = tracks.size

    override fun getItem(position: Int) = tracks[position]

    override fun getItemId(position: Int) = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view =
            convertView
                ?: LayoutInflater.from(context).inflate(R.layout.item_server_track, parent, false)
        val track = tracks[position]
        view
            .findViewById<CoverView>(R.id.track_cover)
            .bind(track.coverUrl, context.getString(R.string.desc_album_cover, track.title))
        view.findViewById<TextView>(R.id.track_title).text = track.title
        view.findViewById<TextView>(R.id.track_subtitle).text = track.subtitle
        return view
    }
}

private data class ServerTrack(val title: String, val subtitle: String, val coverUrl: String?)

private fun fetchTracks(baseUrl: String, offset: Int): List<ServerTrack> {
    val url = URL("$baseUrl/tracks?offset=$offset&limit=${PAGE_SIZE + 1}")
    val connection = url.openConnection() as HttpURLConnection
    try {
        connection.connectTimeout = 10000
        connection.readTimeout = 15000
        connection.useCaches = false
        if (connection.responseCode !in 200..299)
            throw IOException("HTTP ${connection.responseCode}")
        val tracks = connection.inputStream.bufferedReader().use { JSONArray(it.readText()) }
        return List(tracks.length()) { index ->
            val track = tracks.getJSONObject(index)
            val artist = if (track.isNull("artist")) null else track.getString("artist")
            ServerTrack(
                title = track.getString("title"),
                subtitle = artist?.takeIf { it.isNotBlank() } ?: track.getString("provider"),
                coverUrl =
                    if (track.isNull("cover_url")) null
                    else track.getString("cover_url").takeIf { it.isNotBlank() },
            )
        }
    } finally {
        connection.disconnect()
    }
}
