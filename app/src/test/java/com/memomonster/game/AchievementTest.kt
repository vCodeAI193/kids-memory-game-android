package com.memomonster.game

import com.memomonster.game.model.Achievement
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameStats
import com.memomonster.game.model.Highscore
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementTest {

    private val noHighscores = emptyMap<Difficulty, Highscore>()

    private fun unlocked(
        achievement: Achievement,
        stats: GameStats = GameStats(),
        unlockedMonsters: Int = 0,
        totalMonsters: Int = 16,
        highscores: Map<Difficulty, Highscore> = noHighscores,
    ) = achievement.isUnlocked(stats, unlockedMonsters, totalMonsters, highscores)

    @Test
    fun `erster sieg`() {
        assertFalse(unlocked(Achievement.FIRST_WIN))
        assertTrue(unlocked(Achievement.FIRST_WIN, GameStats(gamesWon = 1)))
    }

    @Test
    fun `perfektes spiel`() {
        assertFalse(unlocked(Achievement.PERFECT, GameStats(gamesWon = 5)))
        assertTrue(unlocked(Achievement.PERFECT, GameStats(perfectWins = 1)))
    }

    @Test
    fun `fleissig ab zehn siegen`() {
        assertFalse(unlocked(Achievement.DILIGENT, GameStats(gamesWon = 9)))
        assertTrue(unlocked(Achievement.DILIGENT, GameStats(gamesWon = 10)))
    }

    @Test
    fun `meister ab fuenfundzwanzig siegen`() {
        assertFalse(unlocked(Achievement.MASTER, GameStats(gamesWon = 24)))
        assertTrue(unlocked(Achievement.MASTER, GameStats(gamesWon = 25)))
    }

    @Test
    fun `sammler braucht alle monster`() {
        assertFalse(unlocked(Achievement.COLLECTOR, unlockedMonsters = 15))
        assertTrue(unlocked(Achievement.COLLECTOR, unlockedMonsters = 16))
        // Schutz gegen leere Konfiguration: 0 von 0 gilt nicht als komplett.
        assertFalse(unlocked(Achievement.COLLECTOR, unlockedMonsters = 0, totalMonsters = 0))
    }

    @Test
    fun `profi braucht drei sterne auf schwer`() {
        assertFalse(unlocked(Achievement.PRO))
        assertFalse(
            unlocked(
                Achievement.PRO,
                highscores = mapOf(Difficulty.HARD to Highscore(bestMoves = 12, bestSeconds = 60, bestStars = 2)),
            )
        )
        assertFalse(
            unlocked(
                Achievement.PRO,
                highscores = mapOf(Difficulty.EASY to Highscore(bestMoves = 6, bestSeconds = 30, bestStars = 3)),
            )
        )
        assertTrue(
            unlocked(
                Achievement.PRO,
                highscores = mapOf(Difficulty.HARD to Highscore(bestMoves = 12, bestSeconds = 60, bestStars = 3)),
            )
        )
    }

    @Test
    fun `blitz grenzfaelle`() {
        // 0 bedeutet: noch kein Sieg erfasst -> kein Erfolg.
        assertFalse(unlocked(Achievement.LIGHTNING, GameStats(fastestWinSeconds = 0)))
        assertTrue(unlocked(Achievement.LIGHTNING, GameStats(fastestWinSeconds = 45)))
        assertFalse(unlocked(Achievement.LIGHTNING, GameStats(fastestWinSeconds = 46)))
        assertTrue(unlocked(Achievement.LIGHTNING, GameStats(fastestWinSeconds = 1)))
    }

    @Test
    fun `team braucht zwei spieler sieg`() {
        assertFalse(unlocked(Achievement.TEAM, GameStats(gamesWon = 10)))
        assertTrue(unlocked(Achievement.TEAM, GameStats(twoPlayerWins = 1)))
    }
}
