package com.memomonster.game

import com.memomonster.game.model.DEFAULT_PLAYER_AVATARS
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameMode
import com.memomonster.game.model.nextAvatarId
import com.memomonster.game.model.shouldOfferHint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests für die „Lebendigkeits-Runde": sanfte Hilfe und Spielfiguren-Wahl.
 */
class FeelAndFamilyTest {

    // --- Sanfte Hilfe --------------------------------------------------------

    @Test
    fun `hilfe erst ab drei fehlversuchen`() {
        (0..2).forEach { misses ->
            assertFalse(
                "bei $misses Fehlversuchen darf es noch keine Hilfe geben",
                shouldOfferHint(misses, GameMode.CLASSIC, Difficulty.EASY, playerCount = 1),
            )
        }
        assertTrue(shouldOfferHint(3, GameMode.CLASSIC, Difficulty.EASY, playerCount = 1))
        assertTrue(shouldOfferHint(9, GameMode.CLASSIC, Difficulty.EASY, playerCount = 1))
    }

    @Test
    fun `hilfe nur im leichten klassik-modus fuer einen spieler`() {
        // Anderer Modus
        assertFalse(shouldOfferHint(5, GameMode.SOUND, Difficulty.EASY, playerCount = 1))
        assertFalse(shouldOfferHint(5, GameMode.SEARCH, Difficulty.EASY, playerCount = 1))
        // Höhere Schwierigkeit
        assertFalse(shouldOfferHint(5, GameMode.CLASSIC, Difficulty.MEDIUM, playerCount = 1))
        assertFalse(shouldOfferHint(5, GameMode.CLASSIC, Difficulty.HARD, playerCount = 1))
        // Zu zweit hilft niemand einseitig.
        assertFalse(shouldOfferHint(5, GameMode.CLASSIC, Difficulty.EASY, playerCount = 2))
    }

    // --- Spielfiguren --------------------------------------------------------

    @Test
    fun `avatar wechsel ueberspringt das monster des mitspielers`() {
        // 3 ist vergeben, also folgt auf 2 direkt die 4.
        assertEquals(4, nextAvatarId(current = 2, taken = 3, totalMonsters = 16))
        // Normaler Schritt.
        assertEquals(3, nextAvatarId(current = 2, taken = 9, totalMonsters = 16))
        // Rundumlauf am Ende der Liste.
        assertEquals(0, nextAvatarId(current = 15, taken = 9, totalMonsters = 16))
    }

    @Test
    fun `avatar wechsel bleibt stehen wenn es keine alternative gibt`() {
        // Nur ein Monster insgesamt und das ist vergeben.
        assertEquals(0, nextAvatarId(current = 0, taken = 0, totalMonsters = 1))
        // Kein Motivpool.
        assertEquals(7, nextAvatarId(current = 7, taken = 1, totalMonsters = 0))
    }

    @Test
    fun `avatar wechsel liefert immer eine gueltige id`() {
        var current = DEFAULT_PLAYER_AVATARS[0]
        val taken = DEFAULT_PLAYER_AVATARS[1]
        repeat(40) {
            current = nextAvatarId(current, taken, totalMonsters = 16)
            assertTrue(current in 0 until 16)
            assertNotEquals(taken, current)
        }
    }

    @Test
    fun `vorgabe-avatare sind unterschiedlich`() {
        assertEquals(2, DEFAULT_PLAYER_AVATARS.size)
        assertNotEquals(DEFAULT_PLAYER_AVATARS[0], DEFAULT_PLAYER_AVATARS[1])
    }
}
