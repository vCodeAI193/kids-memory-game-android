package com.memomonster.game

import com.memomonster.game.model.Achievement
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameStats
import com.memomonster.game.model.Highscore
import com.memomonster.game.model.STICKER_COUNT
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests der acht neuen Erfolge – jeweils gesperrt knapp unter der Schwelle
 * und frei genau ab der Schwelle.
 */
class AchievementExtraTest {

    private val noHighscores = emptyMap<Difficulty, Highscore>()

    private fun unlocked(achievement: Achievement, stats: GameStats): Boolean =
        achievement.isUnlocked(stats, unlockedMonsterCount = 0, totalMonsters = 16, highscores = noHighscores)

    @Test
    fun `es gibt sechzehn erfolge`() {
        assertEquals(16, Achievement.entries.size)
    }

    @Test
    fun `profi-erfolg braucht einen sieg im profi-raster`() {
        assertFalse(unlocked(Achievement.EXPERT, GameStats(winsExpert = 0)))
        assertTrue(unlocked(Achievement.EXPERT, GameStats(winsExpert = 1)))
    }

    @Test
    fun `endlos-erfolg ab fuenfzehn paaren`() {
        assertFalse(unlocked(Achievement.ENDLESS, GameStats(bestEndlessPairs = 14)))
        assertTrue(unlocked(Achievement.ENDLESS, GameStats(bestEndlessPairs = 15)))
    }

    @Test
    fun `sternenkonto-erfolg ab fuenfzig sternen`() {
        assertFalse(unlocked(Achievement.STAR_SAVER, GameStats(totalStars = 49)))
        assertTrue(unlocked(Achievement.STAR_SAVER, GameStats(totalStars = 50)))
    }

    @Test
    fun `spieltage-erfolge ab drei und sieben tagen`() {
        assertFalse(unlocked(Achievement.LOYAL, GameStats(dayStreak = 2)))
        assertTrue(unlocked(Achievement.LOYAL, GameStats(dayStreak = 3)))
        assertFalse(unlocked(Achievement.WEEK, GameStats(dayStreak = 6)))
        assertTrue(unlocked(Achievement.WEEK, GameStats(dayStreak = 7)))
    }

    @Test
    fun `sticker-erfolge ab sechs und allen stickern`() {
        assertFalse(unlocked(Achievement.STICKER_FAN, GameStats(stickerCount = 5)))
        assertTrue(unlocked(Achievement.STICKER_FAN, GameStats(stickerCount = 6)))
        assertFalse(unlocked(Achievement.STICKER_MASTER, GameStats(stickerCount = STICKER_COUNT - 1)))
        assertTrue(unlocked(Achievement.STICKER_MASTER, GameStats(stickerCount = STICKER_COUNT)))
    }

    @Test
    fun `allrounder braucht jeden schwierigkeitsgrad`() {
        val fastGeschafft = GameStats(winsEasy = 1, winsMedium = 1, winsHard = 1, winsExpert = 0)
        assertFalse(unlocked(Achievement.ALL_ROUNDER, fastGeschafft))
        assertTrue(unlocked(Achievement.ALL_ROUNDER, fastGeschafft.copy(winsExpert = 1)))
    }

    @Test
    fun `frisches spiel hat noch keinen erfolg`() {
        val neu = GameStats()
        Achievement.entries.forEach { achievement ->
            assertFalse(
                "$achievement darf am Anfang nicht frei sein",
                achievement.isUnlocked(neu, unlockedMonsterCount = 0, totalMonsters = 16, highscores = noHighscores),
            )
        }
    }
}
