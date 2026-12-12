package com.example.kartuprofilpink

import androidx.annotation.StringRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.io.IOException
import java.util.Locale

internal enum class SongShelf(@StringRes val label: Int, val artists: List<String>) {
    INDIE(R.string.rak_indie_indonesia, listOf("Hindia", "Perunggu", "Nadin Amizah")),
    HIP_HOP(R.string.rak_hip_hop_rnb, listOf("Mac Miller", "Anderson .Paak", "SZA")),
}

internal data class ShelfSong(
    val trackName: String?,
    val artistName: String?,
    val artworkUrl100: String? = null,
)

internal data class SongSearchResponse(val results: List<ShelfSong?>?)

internal interface SongShelfService {
    @GET("search?country=ID&media=music&entity=song&attribute=artistTerm&limit=20")
    suspend fun search(@Query("term") artist: String): SongSearchResponse
}

internal object SongShelfApi {
    private val service by lazy {
        Retrofit.Builder()
            .baseUrl("https://itunes.apple.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SongShelfService::class.java)
    }

    suspend fun load(shelf: SongShelf): List<ShelfSong> = coroutineScope {
        val lookups = shelf.artists.map { artist ->
            async {
                try {
                    Result.success(service.search(artist).results.orEmpty().filterNotNull())
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }
        }.awaitAll()
        val results = lookups.mapNotNull { it.getOrNull() }
        if (results.isEmpty()) {
            throw lookups.firstNotNullOfOrNull { it.exceptionOrNull() }
                ?: IOException("No artist search succeeded")
        }
        mixShelfSongs(results)
    }
}

internal fun mixShelfSongs(groups: List<List<ShelfSong>>): List<ShelfSong> {
    val rows = groups.maxOfOrNull { it.size } ?: 0
    return (0 until rows).flatMap { row -> groups.mapNotNull { it.getOrNull(row) } }
        .filter { !it.trackName.isNullOrBlank() && !it.artistName.isNullOrBlank() }
        .distinctBy { song ->
            song.trackName.orEmpty().trim().lowercase(Locale.ROOT) to
                song.artistName.orEmpty().trim().lowercase(Locale.ROOT)
        }
}

internal const val SHELF_PAGE_SIZE = 15

internal fun shuffleShelfSongs(pool: List<ShelfSong>, current: List<ShelfSong>): List<ShelfSong> {
    val (shown, fresh) = pool.partition { it in current }
    val selection = (fresh.shuffled() + shown.shuffled()).take(SHELF_PAGE_SIZE).shuffled()
    return if (selection == current && selection.size > 1) {
        selection.drop(1) + selection.first()
    } else selection
}
