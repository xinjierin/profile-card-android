package com.example.kartuprofilpink

import org.junit.Assert.assertEquals
import org.junit.Test

class SongShelfTest {
    @Test
    fun mixesArtistsAndDropsDuplicateOrIncompleteTracks() {
        val a1 = ShelfSong("Judul A", "Artis A")
        val a2 = ShelfSong("Judul lain", "Artis A")
        val b1 = ShelfSong("Judul B", "Artis B")
        val duplicate = ShelfSong(" judul b ", "ARTIS B")
        val invalid = ShelfSong("", "Artis B")
        assertEquals(listOf(a1, b1, a2), mixShelfSongs(listOf(listOf(a1, a2), listOf(b1, duplicate, invalid))))
    }

    @Test
    fun shufflePrefersUnshownTracksAndLimitsDisplayToFifteen() {
        val groups = List(3) { artist -> List(20) { track -> ShelfSong("Lagu $track", "Artis $artist") } }
        val pool = mixShelfSongs(groups)
        val current = pool.take(SHELF_PAGE_SIZE)
        val shuffled = shuffleShelfSongs(pool, current)
        assertEquals(60, pool.size)
        assertEquals(15, shuffled.toSet().size)
        assertEquals(emptySet<ShelfSong>(), shuffled.toSet().intersect(current.toSet()))
    }

    @Test
    fun shuffleChangesOrderWhenThereAreNoExtraTracks() {
        val current = listOf(ShelfSong("Lagu 1", "Artis"), ShelfSong("Lagu 2", "Artis"))
        assertEquals(current.reversed(), shuffleShelfSongs(current, current))
    }
}
