package com.memomonster.game.model

/**
 * Persistierte Spielstatistiken (Grundlage für Erfolge und Karten-Themes).
 * [fastestWinSeconds] == 0 bedeutet: noch kein 1-Spieler-Sieg erfasst.
 */
data class GameStats(
    val gamesStarted: Int = 0,
    val gamesWon: Int = 0,
    val winsEasy: Int = 0,
    val winsMedium: Int = 0,
    val winsHard: Int = 0,
    val perfectWins: Int = 0,
    val twoPlayerWins: Int = 0,
    val fastestWinSeconds: Int = 0,
)
