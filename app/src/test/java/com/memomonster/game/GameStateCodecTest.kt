package com.memomonster.game

import com.memomonster.game.model.Card
import com.memomonster.game.model.DeckType
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameMode
import com.memomonster.game.model.GameState
import com.memomonster.game.model.GameStateCodec
import com.memomonster.game.model.MapStateBundle
import com.memomonster.game.model.buildShuffledCards
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Save-/Restore-Rundlauf der Prozess-Tod-Sicherung – vollständig ohne Android.
 */
class GameStateCodecTest {

    private fun laufendePartie(): GameState {
        val cards = buildShuffledCards(Difficulty.EXPERT, totalMonsters = 16)
        return GameState(
            // Erstes Paar gefunden, eine weitere Karte offen.
            cards = cards.mapIndexed { index, card ->
                when (index) {
                    0, 1 -> card.copy(isFaceUp = true, isMatched = true)
                    2 -> card.copy(isFaceUp = true)
                    else -> card
                }
            },
            moves = 7,
            difficulty = Difficulty.EXPERT,
            elapsedSeconds = 42,
            playerCount = 2,
            currentPlayer = 1,
            playerScores = listOf(3, 2),
            playerAvatars = listOf(4, 9),
            streak = 2,
            mode = GameMode.ENDLESS,
            deck = DeckType.SHAPES,
            coop = true,
            lupeCharges = 2,
            blitzCharges = 1,
            wirbelCharges = 1,
            shakeUsed = true,
            // Transiente Felder – sie dürfen die Sicherung nicht überleben.
            shakingIds = setOf(3, 4),
            suspenseIds = setOf(5, 6),
            hintId = 7,
            celebrations = 5,
            isPeeking = true,
        )
    }

    @Test
    fun `rundlauf erhaelt alle dauerhaften felder`() {
        val bundle = MapStateBundle()
        val original = laufendePartie()
        GameStateCodec.save(original, "GAME", bundle)

        val restored = GameStateCodec.restore(bundle)
        assertNotNull(restored)
        requireNotNull(restored)
        assertTrue(restored.hasGame)
        assertEquals("GAME", restored.screenName)

        val state = restored.state
        assertEquals(original.difficulty, state.difficulty)
        assertEquals(original.mode, state.mode)
        assertEquals(original.deck, state.deck)
        assertEquals(original.coop, state.coop)
        assertEquals(original.moves, state.moves)
        assertEquals(original.elapsedSeconds, state.elapsedSeconds)
        assertEquals(original.playerCount, state.playerCount)
        assertEquals(original.currentPlayer, state.currentPlayer)
        assertEquals(original.playerScores, state.playerScores)
        assertEquals(original.playerAvatars, state.playerAvatars)
        assertEquals(original.streak, state.streak)
        assertEquals(original.lupeCharges, state.lupeCharges)
        assertEquals(original.blitzCharges, state.blitzCharges)
        assertEquals(original.wirbelCharges, state.wirbelCharges)
        assertEquals(original.shakeUsed, state.shakeUsed)

        // Karten: gleiche Reihenfolge, gleiche Motive, gleiche Varianten.
        assertEquals(original.cards.map { it.monsterId }, state.cards.map { it.monsterId })
        assertEquals(original.cards.map { it.faceVariant }, state.cards.map { it.faceVariant })
        assertEquals(original.cards.map { it.id }, state.cards.map { it.id })
    }

    @Test
    fun `laufende partie kommt pausiert und ohne halb offene karten zurueck`() {
        val bundle = MapStateBundle()
        GameStateCodec.save(laufendePartie(), "GAME", bundle)
        val state = requireNotNull(GameStateCodec.restore(bundle)).state

        assertTrue(state.isPaused)
        // Gefundene Paare bleiben offen, alles andere liegt wieder verdeckt.
        state.cards.forEach { card ->
            assertEquals(card.isMatched, card.isFaceUp)
        }
    }

    @Test
    fun `transiente felder werden nicht gesichert`() {
        val bundle = MapStateBundle()
        GameStateCodec.save(laufendePartie(), "GAME", bundle)
        val state = requireNotNull(GameStateCodec.restore(bundle)).state

        assertTrue(state.shakingIds.isEmpty())
        assertTrue(state.suspenseIds.isEmpty())
        assertTrue(state.newlyUnlocked.isEmpty())
        assertNull(state.hintId)
        assertFalse(state.isPeeking)
        assertEquals(0, state.celebrations)
    }

    @Test
    fun `suchziel wird wiederhergestellt`() {
        val bundle = MapStateBundle()
        val cards = listOf(
            Card(0, monsterId = 5), Card(1, monsterId = 5, faceVariant = 1),
            Card(2, monsterId = 8), Card(3, monsterId = 8, faceVariant = 1),
        )
        GameStateCodec.save(
            GameState(cards = cards, mode = GameMode.SEARCH, searchTargetId = 8),
            "GAME",
            bundle,
        )
        val state = requireNotNull(GameStateCodec.restore(bundle)).state
        assertEquals(8, state.searchTargetId)
    }

    @Test
    fun `ohne bildschirm gibt es nichts wiederherzustellen`() {
        assertNull(GameStateCodec.restore(MapStateBundle()))
    }

    @Test
    fun `defekte kartendaten liefern nur die navigation`() {
        val bundle = MapStateBundle()
        GameStateCodec.save(laufendePartie(), "COLLECTION", bundle)
        // Kartenliste geht verloren – der Rest muss trotzdem tragfähig bleiben.
        bundle.remove(GameStateCodec.KEY_MONSTERS)

        val restored = requireNotNull(GameStateCodec.restore(bundle))
        assertFalse(restored.hasGame)
        assertEquals("COLLECTION", restored.screenName)
        assertTrue(restored.state.cards.isEmpty())
    }

    @Test
    fun `unbekannte enum-namen fallen auf sinnvolle vorgaben zurueck`() {
        val bundle = MapStateBundle()
        GameStateCodec.save(laufendePartie(), "GAME", bundle)
        bundle.putString("mode", "GIBT_ES_NICHT")
        bundle.putString("deck", "GIBT_ES_AUCH_NICHT")

        val state = requireNotNull(GameStateCodec.restore(bundle)).state
        assertEquals(GameMode.CLASSIC, state.mode)
        assertEquals(DeckType.MONSTERS, state.deck)
    }
}
