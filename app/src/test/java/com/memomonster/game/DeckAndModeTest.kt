package com.memomonster.game

import com.memomonster.game.model.CUSTOM_MONSTER_ID
import com.memomonster.game.model.Card
import com.memomonster.game.model.DeckType
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameMode
import com.memomonster.game.model.buildShuffledCards
import com.memomonster.game.model.effectiveDeckFor
import com.memomonster.game.model.landscapeColumns
import com.memomonster.game.model.pickFreshMonster
import com.memomonster.game.model.previewMillisFor
import com.memomonster.game.model.replaceMatchedPair
import com.memomonster.game.model.shuffleHiddenCards
import com.memomonster.game.model.symbolIndices
import com.memomonster.game.model.wirbelChargeAfterMatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests für die neuen Grade, Decks und Spielmodi.
 */
class DeckAndModeTest {

    private val totalMonsters = 16

    // --- Profi-Grad & Deckaufbau ---------------------------------------------

    @Test
    fun `profi-raster hat dreissig karten`() {
        assertEquals(30, Difficulty.EXPERT.cardCount)
        assertEquals(15, Difficulty.EXPERT.pairCount)
        // Der Motivpool muss auch für den größten Grad reichen.
        assertTrue(totalMonsters >= Difficulty.EXPERT.pairCount)
    }

    @Test
    fun `jedes paar hat beide darstellungsvarianten`() {
        repeat(30) {
            Difficulty.entries.forEach { difficulty ->
                val cards = buildShuffledCards(difficulty, totalMonsters)
                assertEquals(difficulty.cardCount, cards.size)
                cards.forEachIndexed { index, card -> assertEquals(index, card.id) }
                cards.groupBy { it.monsterId }.forEach { (monsterId, pair) ->
                    assertEquals("Monster $monsterId", 2, pair.size)
                    // Genau eine Karte je Variante – sonst funktionieren
                    // Zahlen- und Formen-Deck nicht.
                    assertEquals(setOf(0, 1), pair.map { it.faceVariant }.toSet())
                }
            }
        }
    }

    @Test
    fun `lieblingsmonster ist immer im deck`() {
        repeat(30) {
            val cards = buildShuffledCards(
                Difficulty.EASY,
                totalMonsters,
                favoriteMonsterId = 11,
            )
            assertEquals(2, cards.count { it.monsterId == 11 })
            assertEquals(Difficulty.EASY.pairCount, cards.map { it.monsterId }.distinct().size)
        }
    }

    @Test
    fun `eigenes monster und lieblingsmonster verdraengen sich nicht`() {
        repeat(30) {
            val cards = buildShuffledCards(
                Difficulty.EASY,
                totalMonsters,
                customEnabled = true,
                favoriteMonsterId = 4,
            )
            assertEquals(2, cards.count { it.monsterId == CUSTOM_MONSTER_ID })
            assertEquals(2, cards.count { it.monsterId == 4 })
            assertEquals(Difficulty.EASY.cardCount, cards.size)
        }
    }

    // --- Symbolzuordnung der Lern-Decks --------------------------------------

    @Test
    fun `symbolindizes sind eindeutig und luekenlos`() {
        Difficulty.entries.forEach { difficulty ->
            val cards = buildShuffledCards(difficulty, totalMonsters)
            val symbols = symbolIndices(cards)
            assertEquals(difficulty.pairCount, symbols.size)
            // 0 … pairCount-1, jeder Index genau einmal.
            assertEquals((0 until difficulty.pairCount).toSet(), symbols.values.toSet())
            // Beide Karten eines Paares zeigen dasselbe Symbol.
            cards.forEach { card -> assertNotNull(symbols[card.monsterId]) }
        }
    }

    @Test
    fun `lern-decks gibt es nur im klassikmodus`() {
        DeckType.entries.forEach { deck ->
            // Klassik: freie Wahl.
            assertEquals(deck, effectiveDeckFor(GameMode.CLASSIC, deck))
            // Alle anderen Modi spielen mit Monstern.
            listOf(GameMode.SOUND, GameMode.SEARCH, GameMode.ENDLESS).forEach { mode ->
                assertEquals(
                    "$mode darf kein Lern-Deck erzwingen",
                    DeckType.MONSTERS,
                    effectiveDeckFor(mode, deck),
                )
            }
        }
    }

    // --- Endlos-Modus ---------------------------------------------------------

    @Test
    fun `endlos ersetzt das gefundene paar durch ein neues monster`() {
        val cards = listOf(
            Card(0, monsterId = 3, isFaceUp = true, isMatched = true, faceVariant = 0),
            Card(1, monsterId = 3, isFaceUp = true, isMatched = true, faceVariant = 1),
            Card(2, monsterId = 7),
            Card(3, monsterId = 7, faceVariant = 1),
        )
        val next = replaceMatchedPair(cards, monsterId = 3, newMonsterId = 9)

        assertEquals(4, next.size)
        // Kartenplätze bleiben erhalten, Inhalt ist neu und wieder verdeckt.
        assertEquals(listOf(0, 1, 2, 3), next.map { it.id })
        assertEquals(2, next.count { it.monsterId == 9 })
        assertTrue(next.filter { it.monsterId == 9 }.none { it.isMatched || it.isFaceUp })
        assertEquals(setOf(0, 1), next.filter { it.monsterId == 9 }.map { it.faceVariant }.toSet())
        // Das unbeteiligte Paar bleibt unangetastet.
        assertEquals(2, next.count { it.monsterId == 7 })
    }

    @Test
    fun `frisches monster liegt nicht schon auf dem feld`() {
        val cards = listOf(
            Card(0, monsterId = 0), Card(1, monsterId = 0),
            Card(2, monsterId = 1), Card(3, monsterId = 1),
        )
        repeat(50) {
            val fresh = pickFreshMonster(cards, totalMonsters = 4, replacing = 0)
            assertNotNull(fresh)
            assertTrue(fresh in listOf(2, 3))
        }
    }

    @Test
    fun `ohne freies monster bleibt es beim alten`() {
        val cards = listOf(Card(0, monsterId = 0), Card(1, monsterId = 0))
        assertEquals(0, pickFreshMonster(cards, totalMonsters = 1, replacing = 0))
    }

    // --- Mischen (Wirbel & Schütteln) ----------------------------------------

    @Test
    fun `mischen bewegt nur verdeckte ungefundene karten`() {
        val cards = listOf(
            Card(0, monsterId = 1, isMatched = true, isFaceUp = true),
            Card(1, monsterId = 1, isMatched = true, isFaceUp = true),
            Card(2, monsterId = 2, isFaceUp = true),
            Card(3, monsterId = 3),
            Card(4, monsterId = 4),
            Card(5, monsterId = 5),
        )
        // Umkehr als deterministische „Mischung".
        val mixed = shuffleHiddenCards(cards) { it.reversed() }

        // Gefundene und offene Karten behalten ihren Inhalt.
        assertEquals(1, mixed[0].monsterId)
        assertEquals(1, mixed[1].monsterId)
        assertEquals(2, mixed[2].monsterId)
        // Die drei beweglichen Karten tauschen ihre Inhalte über Kreuz.
        assertEquals(5, mixed[3].monsterId)
        assertEquals(4, mixed[4].monsterId)
        assertEquals(3, mixed[5].monsterId)
        // … und die Motivmenge bleibt insgesamt gleich.
        assertEquals(
            cards.map { it.monsterId }.sorted(),
            mixed.map { it.monsterId }.sorted(),
        )
    }

    @Test
    fun `mischen laesst zu kleine felder unveraendert`() {
        val cards = listOf(Card(0, monsterId = 1), Card(1, monsterId = 1, isMatched = true))
        assertEquals(cards, shuffleHiddenCards(cards) { it.reversed() })
    }

    @Test
    fun `mischen erhaelt alle motive`() {
        repeat(30) {
            val cards = buildShuffledCards(Difficulty.HARD, totalMonsters)
            val mixed = shuffleHiddenCards(cards) { it.shuffled() }
            assertEquals(
                cards.map { it.monsterId }.sorted(),
                mixed.map { it.monsterId }.sorted(),
            )
            assertEquals(cards.map { it.id }, mixed.map { it.id })
        }
    }

    // --- Wirbel-Joker & adaptive Vorschau ------------------------------------

    @Test
    fun `wirbel gibt es ab serie sieben und nur einmal`() {
        (1..6).forEach { streak ->
            assertEquals(0, wirbelChargeAfterMatch(streak, wirbel = 0))
        }
        assertEquals(1, wirbelChargeAfterMatch(7, wirbel = 0))
        assertEquals(1, wirbelChargeAfterMatch(7, wirbel = 1))
        assertEquals(0, wirbelChargeAfterMatch(8, wirbel = 0))
    }

    @Test
    fun `vorschau wird mit erfahrung kuerzer und bleibt im rahmen`() {
        val anfang = previewMillisFor(Difficulty.EASY, gamesWon = 0, lastGameStars = 0)
        val routine = previewMillisFor(Difficulty.EASY, gamesWon = 20, lastGameStars = 3)
        assertTrue("Routine muss kürzer sein: $anfang / $routine", routine < anfang)

        // Nach einer schwachen Partie gibt es wieder etwas mehr Zeit.
        val nachSchwacherPartie = previewMillisFor(Difficulty.MEDIUM, gamesWon = 5, lastGameStars = 1)
        val nachStarkerPartie = previewMillisFor(Difficulty.MEDIUM, gamesWon = 5, lastGameStars = 3)
        assertTrue(nachSchwacherPartie > nachStarkerPartie)

        // Grenzen gelten immer.
        Difficulty.entries.forEach { difficulty ->
            listOf(0, 1, 5, 50, 500).forEach { wins ->
                (0..3).forEach { stars ->
                    val value = previewMillisFor(difficulty, wins, stars)
                    assertTrue("$difficulty/$wins/$stars = $value", value in 900L..2600L)
                }
            }
        }
    }

    // --- Querformat -----------------------------------------------------------

    @Test
    fun `landscape verteilt alle grade ohne scrollen`() {
        assertEquals(6, landscapeColumns(Difficulty.EASY.cardCount))
        assertEquals(8, landscapeColumns(Difficulty.MEDIUM.cardCount))
        assertEquals(10, landscapeColumns(Difficulty.HARD.cardCount))
        // Profi: drei Reihen à 10 statt 15 winziger Spalten.
        assertEquals(10, landscapeColumns(Difficulty.EXPERT.cardCount))
        assertFalse(landscapeColumns(Difficulty.EXPERT.cardCount) > 10)
    }
}
