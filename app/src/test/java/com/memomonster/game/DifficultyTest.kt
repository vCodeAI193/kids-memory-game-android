package com.memomonster.game

import com.memomonster.game.model.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Test

class DifficultyTest {

    @Test
    fun `raster und paarzahlen stimmen`() {
        assertEquals(12, Difficulty.EASY.cardCount)
        assertEquals(6, Difficulty.EASY.pairCount)
        assertEquals(16, Difficulty.MEDIUM.cardCount)
        assertEquals(8, Difficulty.MEDIUM.pairCount)
        assertEquals(20, Difficulty.HARD.cardCount)
        assertEquals(10, Difficulty.HARD.pairCount)
    }

    @Test
    fun `easy sterne grenzwerte`() {
        // 6 Paare: 3 Sterne bis 8 Züge (6*7/5=8), 2 Sterne bis 12 Züge.
        assertEquals(3, Difficulty.EASY.starsForMoves(6))  // perfektes Spiel
        assertEquals(3, Difficulty.EASY.starsForMoves(8))
        assertEquals(2, Difficulty.EASY.starsForMoves(9))
        assertEquals(2, Difficulty.EASY.starsForMoves(12))
        assertEquals(1, Difficulty.EASY.starsForMoves(13))
        assertEquals(1, Difficulty.EASY.starsForMoves(100))
    }

    @Test
    fun `medium sterne grenzwerte`() {
        // 8 Paare: 3 Sterne bis 11 Züge (8*7/5=11), 2 Sterne bis 16 Züge.
        assertEquals(3, Difficulty.MEDIUM.starsForMoves(8))
        assertEquals(3, Difficulty.MEDIUM.starsForMoves(11))
        assertEquals(2, Difficulty.MEDIUM.starsForMoves(12))
        assertEquals(2, Difficulty.MEDIUM.starsForMoves(16))
        assertEquals(1, Difficulty.MEDIUM.starsForMoves(17))
    }

    @Test
    fun `sterne sinken nie bei mehr zuegen`() {
        // Eigenschaftstest: Mehr Züge dürfen niemals mehr Sterne ergeben.
        Difficulty.entries.forEach { d ->
            var previous = 3
            (1..60).forEach { moves ->
                val stars = d.starsForMoves(moves)
                org.junit.Assert.assertTrue(
                    "$d: $moves Züge ergaben $stars Sterne nach zuvor $previous",
                    stars <= previous,
                )
                previous = stars
            }
        }
    }

    @Test
    fun `hard sterne grenzwerte`() {
        // 10 Paare: 3 Sterne bis 14 Züge (10*7/5=14), 2 Sterne bis 20 Züge.
        assertEquals(3, Difficulty.HARD.starsForMoves(10))
        assertEquals(3, Difficulty.HARD.starsForMoves(14))
        assertEquals(2, Difficulty.HARD.starsForMoves(15))
        assertEquals(2, Difficulty.HARD.starsForMoves(20))
        assertEquals(1, Difficulty.HARD.starsForMoves(21))
    }
}
