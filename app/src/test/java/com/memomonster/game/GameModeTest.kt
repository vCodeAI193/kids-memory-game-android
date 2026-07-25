package com.memomonster.game

import com.memomonster.game.model.CUSTOM_MONSTER_ID
import com.memomonster.game.model.Card
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.buildShuffledCards
import com.memomonster.game.model.jokerChargesAfterMatch
import com.memomonster.game.model.pickNextSearchTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameModeTest {

    // --- Suchspiel: Zielauswahl ----------------------------------------------

    @Test
    fun `suchziel ist immer ein noch nicht gefundenes monster`() {
        val cards = listOf(
            Card(0, monsterId = 3, isMatched = true),
            Card(1, monsterId = 3, isMatched = true),
            Card(2, monsterId = 7),
            Card(3, monsterId = 7),
            Card(4, monsterId = 5),
            Card(5, monsterId = 5),
        )
        repeat(50) {
            val target = pickNextSearchTarget(cards)
            assertTrue(target == 7 || target == 5)
        }
    }

    @Test
    fun `suchziel ist null wenn alles gefunden`() {
        val cards = listOf(
            Card(0, monsterId = 1, isMatched = true),
            Card(1, monsterId = 1, isMatched = true),
        )
        assertNull(pickNextSearchTarget(cards))
    }

    // --- Joker-Vergabe --------------------------------------------------------

    @Test
    fun `lupe bei serie drei, blitz bei serie fuenf`() {
        assertEquals(0 to 0, jokerChargesAfterMatch(streak = 1, lupe = 0, blitz = 0))
        assertEquals(0 to 0, jokerChargesAfterMatch(streak = 2, lupe = 0, blitz = 0))
        assertEquals(1 to 0, jokerChargesAfterMatch(streak = 3, lupe = 0, blitz = 0))
        assertEquals(1 to 0, jokerChargesAfterMatch(streak = 4, lupe = 1, blitz = 0))
        assertEquals(1 to 1, jokerChargesAfterMatch(streak = 5, lupe = 1, blitz = 0))
        assertEquals(1 to 1, jokerChargesAfterMatch(streak = 6, lupe = 1, blitz = 1))
    }

    @Test
    fun `joker sind gedeckelt`() {
        // Lupe maximal 2, Blitz maximal 1.
        assertEquals(2 to 0, jokerChargesAfterMatch(streak = 3, lupe = 2, blitz = 0))
        assertEquals(0 to 1, jokerChargesAfterMatch(streak = 5, lupe = 0, blitz = 1))
    }

    // --- Eigenes Monster im Deck ---------------------------------------------

    @Test
    fun `eigenes monster ersetzt genau ein motiv`() {
        repeat(50) {
            val cards = buildShuffledCards(
                Difficulty.EASY,
                totalMonsters = 16,
                customEnabled = true,
            )
            // Genau ein Paar trägt die Sonder-ID; Deckgröße bleibt korrekt.
            assertEquals(Difficulty.EASY.cardCount, cards.size)
            assertEquals(2, cards.count { it.monsterId == CUSTOM_MONSTER_ID })
            val counts = cards.groupingBy { it.monsterId }.eachCount()
            assertEquals(Difficulty.EASY.pairCount, counts.size)
            assertTrue(counts.values.all { it == 2 })
        }
    }

    @Test
    fun `ohne werkstatt kein eigenes monster im deck`() {
        repeat(20) {
            val cards = buildShuffledCards(Difficulty.HARD, totalMonsters = 16)
            assertTrue(cards.none { it.monsterId == CUSTOM_MONSTER_ID })
        }
    }
}
