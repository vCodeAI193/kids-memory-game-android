package com.memomonster.game.model

/**
 * Die acht Erfolge. Sie werden nicht separat persistiert, sondern bei Bedarf
 * aus Statistiken, Sammelalbum und Bestwerten abgeleitet.
 */
enum class Achievement {
    FIRST_WIN,      // erster Sieg
    PERFECT,        // ein 3-Sterne-Sieg
    DILIGENT,       // 10 Siege
    MASTER,         // 25 Siege
    COLLECTOR,      // alle Monster entdeckt
    PRO,            // 3 Sterne auf Schwer
    LIGHTNING,      // 1P-Sieg in höchstens 45 Sekunden
    TEAM;           // eine 2-Spieler-Partie gewonnen

    fun isUnlocked(
        stats: GameStats,
        unlockedMonsterCount: Int,
        totalMonsters: Int,
        highscores: Map<Difficulty, Highscore>,
    ): Boolean = when (this) {
        FIRST_WIN -> stats.gamesWon >= 1
        PERFECT -> stats.perfectWins >= 1
        DILIGENT -> stats.gamesWon >= 10
        MASTER -> stats.gamesWon >= 25
        COLLECTOR -> totalMonsters > 0 && unlockedMonsterCount >= totalMonsters
        PRO -> (highscores[Difficulty.HARD]?.bestStars ?: 0) >= 3
        LIGHTNING -> stats.fastestWinSeconds in 1..45
        TEAM -> stats.twoPlayerWins >= 1
    }
}
