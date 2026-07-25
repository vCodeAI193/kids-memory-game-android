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
    val winsExpert: Int = 0,
    val perfectWins: Int = 0,
    val twoPlayerWins: Int = 0,
    val fastestWinSeconds: Int = 0,
    // Summe aller je erspielten Sterne (Sternenkonto).
    val totalStars: Int = 0,
    // Sterne der zuletzt beendeten 1-Spieler-Partie (adaptive Vorschau).
    val lastGameStars: Int = 0,
    // Spieltage in Folge.
    val dayStreak: Int = 0,
    // Bestwert im Endlos-Modus (gefundene Paare am Stück).
    val bestEndlessPairs: Int = 0,
    // Anzahl verdienter Sticker.
    val stickerCount: Int = 0,
)
