package com.memomonster.game

import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.buildShuffledCards
import com.memomonster.game.model.landscapeColumns
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLogicTest {

    private val totalMonsters = 16

    @Test
    fun `deck invarianten fuer alle schwierigkeitsgrade`() {
        // Das Deck wird gemischt – die Invarianten müssen für jede Mischung gelten.
        repeat(50) {
            Difficulty.entries.forEach { difficulty ->
                val cards = buildShuffledCards(difficulty, totalMonsters)

                // Richtige Kartenzahl.
                assertEquals(difficulty.cardCount, cards.size)

                // IDs entsprechen den Listenindizes (Voraussetzung für den
                // SavedStateHandle-Restore).
                cards.forEachIndexed { index, card -> assertEquals(index, card.id) }

                // Jedes Monster kommt genau zweimal vor.
                val counts = cards.groupingBy { it.monsterId }.eachCount()
                assertEquals(difficulty.pairCount, counts.size)
                assertTrue(counts.values.all { it == 2 })

                // Nur gültige Monster-IDs.
                assertTrue(cards.all { it.monsterId in 0 until totalMonsters })
            }
        }
    }

    @Test
    fun `deck startet verdeckt oder offen je nach parameter`() {
        val hidden = buildShuffledCards(Difficulty.EASY, totalMonsters)
        assertTrue(hidden.none { it.isFaceUp })
        assertFalse(hidden.any { it.isMatched })

        val preview = buildShuffledCards(Difficulty.EASY, totalMonsters, faceUp = true)
        assertTrue(preview.all { it.isFaceUp })
    }

    @Test
    fun `genug monster fuer den schwersten grad`() {
        // HARD braucht 10 verschiedene Monster – der Motivpool muss reichen.
        assertTrue(totalMonsters >= Difficulty.HARD.pairCount)
    }

    @Test
    fun `landscape ordnet alle grade in zwei reihen`() {
        assertEquals(6, landscapeColumns(Difficulty.EASY.cardCount))
        assertEquals(8, landscapeColumns(Difficulty.MEDIUM.cardCount))
        assertEquals(10, landscapeColumns(Difficulty.HARD.cardCount))
    }
}
