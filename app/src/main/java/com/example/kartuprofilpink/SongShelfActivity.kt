package com.example.kartuprofilpink

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException

class SongShelfActivity : AppCompatActivity() {
    private lateinit var tabs: TabLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_song_shelf)

        findViewById<MaterialToolbar>(R.id.songToolbar).setNavigationOnClickListener { finish() }
        tabs = findViewById(R.id.songTabs)
        val status = findViewById<TextView>(R.id.songStatus)
        val progress = findViewById<LinearProgressIndicator>(R.id.songProgress)
        val retry = findViewById<MaterialButton>(R.id.btnUlangLagu)
        val shuffle = findViewById<MaterialButton>(R.id.btnAcakLagu)
        val list = findViewById<RecyclerView>(R.id.songList)
        val adapter = SongShelfAdapter(::bukaLagu)
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter
        val shelves = SongShelf.entries
        shelves.forEach { shelf -> tabs.addTab(tabs.newTab().setText(shelf.label)) }
        val posisi = savedInstanceState?.getInt("rak_lagu") ?: 0
        tabs.selectTab(tabs.getTabAt(posisi) ?: tabs.getTabAt(0))

        val cache = mutableMapOf<SongShelf, List<ShelfSong>>()
        var ditampilkan = emptyList<ShelfSong>()
        var pekerjaan: Job? = null

        fun tampilkan(songs: List<ShelfSong>) {
            ditampilkan = songs
            adapter.submitList(songs)
            list.scrollToPosition(0)
            status.text = if (songs.isEmpty()) getString(R.string.lagu_kosong)
            else getString(R.string.jumlah_lagu, songs.size)
        }

        fun muatRak() {
            val shelf = shelves.getOrNull(tabs.selectedTabPosition) ?: return
            pekerjaan?.cancel()
            pekerjaan = lifecycleScope.launch {
                adapter.submitList(emptyList())
                progress.isVisible = true
                retry.isVisible = false
                shuffle.isVisible = false
                status.setText(R.string.lagu_memuat)
                try {
                    val songs = cache[shelf] ?: SongShelfApi.load(shelf).also {
                        if (it.isNotEmpty()) cache[shelf] = it
                    }
                    tampilkan(songs.take(SHELF_PAGE_SIZE))
                    shuffle.isVisible = songs.size > 1
                    retry.isVisible = songs.isEmpty()
                } catch (e: CancellationException) {
                    throw e
                } catch (_: IOException) {
                    status.setText(R.string.gagal_terhubung)
                    retry.isVisible = true
                } catch (_: Exception) {
                    status.setText(R.string.lagu_gagal)
                    retry.isVisible = true
                } finally {
                    if (isActive) progress.isVisible = false
                }
            }
        }

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = muatRak()
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = Unit
        })
        retry.setOnClickListener { muatRak() }
        shuffle.setOnClickListener {
            val shelf = shelves.getOrNull(tabs.selectedTabPosition) ?: return@setOnClickListener
            val pool = cache[shelf] ?: return@setOnClickListener
            tampilkan(shuffleShelfSongs(pool, ditampilkan))
        }
        muatRak()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("rak_lagu", tabs.selectedTabPosition)
        super.onSaveInstanceState(outState)
    }

    private fun bukaLagu(song: ShelfSong) {
        val link = Uri.Builder()
            .scheme("https")
            .authority("www.youtube.com")
            .appendPath("results")
            .appendQueryParameter("search_query", "${song.trackName.orEmpty()} ${song.artistName.orEmpty()}")
            .build()
        try {
            startActivity(Intent(Intent.ACTION_VIEW, link))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.tautan_lagu_tidak_tersedia, Toast.LENGTH_SHORT).show()
        }
    }
}

private class SongShelfAdapter(private val buka: (ShelfSong) -> Unit) :
    ListAdapter<ShelfSong, SongShelfAdapter.Row>(object : DiffUtil.ItemCallback<ShelfSong>() {
        override fun areItemsTheSame(old: ShelfSong, new: ShelfSong) =
            old.trackName == new.trackName && old.artistName == new.artistName

        override fun areContentsTheSame(old: ShelfSong, new: ShelfSong) = old == new
    }) {
    class Row(view: View) : RecyclerView.ViewHolder(view) {
        val cover: ImageView = view.findViewById(R.id.songCover)
        val title: TextView = view.findViewById(R.id.songTitle)
        val artist: TextView = view.findViewById(R.id.songArtist)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Row = Row(
        LayoutInflater.from(parent.context).inflate(R.layout.item_shelf_song, parent, false)
    )

    override fun onBindViewHolder(holder: Row, position: Int) {
        val song = getItem(position)
        holder.title.text = song.trackName
        holder.artist.text = song.artistName
        holder.cover.load(song.artworkUrl100?.takeIf { it.startsWith("https://") }) {
            placeholder(R.drawable.ic_album_placeholder)
            error(R.drawable.ic_album_placeholder)
            fallback(R.drawable.ic_album_placeholder)
        }
        holder.itemView.setOnClickListener { buka(song) }
    }
}
