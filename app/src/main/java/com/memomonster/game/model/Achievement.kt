package com.memomonster.game.model

/**
 * Die sechzehn Erfolge. Sie werden nicht separat persistiert, sondern bei
 * Bedarf aus Statistiken, Sammelalbum und Bestwerten abgeleitet.
 */
enum class Achievement {
    FIRST_WIN,      // erster Sieg
    PERFECT,        // ein 3-Sterne-Sieg
    DILIGENT,       // 10 Siege
    MASTER,         // 25 Siege
    COLLECTOR,      // alle Monster entdeckt
    PRO,            // 3 Sterne auf Schwer
    LIGHTNING,      // 1P-Sieg in höchstens 45 Sekunden
    TEAM,           // eine 2-Spieler-Partie gewonnen
    EXPERT,         // eine Partie im Profi-Raster gewonnen
    ENDLESS,        // 15 Paare am Stück im Endlos-Modus
    STAR_SAVER,     // 50 Sterne auf dem Sternenkonto
    LOYAL,          // an drei Tagen in Folge gespielt
    WEEK,           // an sieben Tagen in Folge gespielt
    STICKER_FAN,    // sechs Sticker verdient
    STICKER_MASTER, // alle zwölf Sticker verdient
    ALL_ROUNDER;    // jeden Schwierigkeitsgrad mindestens einmal gewonnen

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
        EXPERT -> stats.winsExpert >= 1
        ENDLESS -> stats.bestEndlessPairs >= 15
        STAR_SAVER -> stats.totalStars >= 50
        LOYAL -> stats.dayStreak >= 3
        WEEK -> stats.dayStreak >= 7
        STICKER_FAN -> stats.stickerCount >= 6
        STICKER_MASTER -> stats.stickerCount >= STICKER_COUNT
        ALL_ROUNDER -> stats.winsEasy >= 1 && stats.winsMedium >= 1 &&
            stats.winsHard >= 1 && stats.winsExpert >= 1
    }
}
