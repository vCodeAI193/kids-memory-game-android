package com.memomonster.game

import com.memomonster.game.model.Highscore
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HighscoreTest {

    @Test
    fun `erstes ergebnis ist immer ein rekord`() {
        assertTrue(Highscore().isImprovedBy(moves = 30, seconds = 300))
    }

    @Test
    fun `weniger zuege schlagen den bestwert`() {
        val best = Highscore(bestMoves = 10, bestSeconds = 60)
        assertTrue(best.isImprovedBy(moves = 9, seconds = 999))
        assertFalse(best.isImprovedBy(moves = 11, seconds = 1))
    }

    @Test
    fun `bei gleichen zuegen entscheidet die zeit`() {
        val best = Highscore(bestMoves = 10, bestSeconds = 60)
        assertTrue(best.isImprovedBy(moves = 10, seconds = 59))
        assertFalse(best.isImprovedBy(moves = 10, seconds = 60))
        assertFalse(best.isImprovedBy(moves = 10, seconds = 61))
    }
}
