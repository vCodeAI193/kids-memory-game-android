package com.memomonster.game.model

/**
 * Schwierigkeitsgrade mit zugehöriger Rasterform.
 *
 * @param columns Spalten des Rasters
 * @param rows Zeilen des Rasters
 */
enum class Difficulty(val columns: Int, val rows: Int) {
    EASY(4, 3),   // 12 Karten
    MEDIUM(4, 4), // 16 Karten
    HARD(5, 4);   // 20 Karten

    val cardCount: Int get() = columns * rows
    val pairCount: Int get() = cardCount / 2

    /**
     * Sternebewertung (1–3) rein anhand der Züge – deterministisch und kinderfair.
     * Ein perfektes Spiel braucht [pairCount] Züge.
     * - 3 Sterne bis `pairCount * 7 / 5` Züge
     * - 2 Sterne bis `pairCount * 2` Züge
     * - sonst 1 Stern
     */
    fun starsForMoves(moves: Int): Int {
        val threeStarMax = pairCount * 7 / 5
        val twoStarMax = pairCount * 2
        return when {
            moves <= threeStarMax -> 3
            moves <= twoStarMax -> 2
            else -> 1
        }
    }
}

/**
 * Baut ein frisch gemischtes Kartendeck: [Difficulty.pairCount] zufällig
 * gewählte Monstermotive, jedes doppelt, gemischt; die Karten-IDs entsprechen
 * den Listenindizes. Pure Funktion – auch von Unit-Tests genutzt.
 */
fun buildShuffledCards(
    difficulty: Difficulty,
    totalMonsters: Int,
    faceUp: Boolean = false,
): List<Card> {
    val monsters = (0 until totalMonsters).shuffled().take(difficulty.pairCount)
    return monsters
        .flatMap { monsterId -> listOf(monsterId, monsterId) }
        .shuffled()
        .mapIndexed { index, monsterId ->
            Card(id = index, monsterId = monsterId, isFaceUp = faceUp)
        }
}

/**
 * Kompletter, unveränderlicher Zustand einer Partie.
 */
data class GameState(
    val cards: List<Card> = emptyList(),
    val moves: Int = 0,
    val isWon: Boolean = false,
    val difficulty: Difficulty = Difficulty.EASY,
    // Verstrichene Spielzeit in Sekunden.
    val elapsedSeconds: Int = 0,
    // Spiel pausiert (Overlay sichtbar, Timer gestoppt).
    val isPaused: Boolean = false,
    // Kurze Anfangsvorschau: alle Karten offen, Eingabe gesperrt.
    val isPreviewing: Boolean = false,
    // Beim Gewinn erreichte Sterne (1–3), nur im 1-Spieler-Modus.
    val starsEarned: Int = 0,
    // Beim Gewinn: neuer Bestwert für diesen Schwierigkeitsgrad erzielt (nur 1P).
    val isNewRecord: Boolean = false,
    // Anzahl der Spieler (1 oder 2, Pass-and-Play).
    val playerCount: Int = 1,
    // Index des Spielers, der gerade dran ist (0 oder 1).
    val currentPlayer: Int = 0,
    // Gefundene Paare je Spieler.
    val playerScores: List<Int> = listOf(0, 0),
    // Treffer in Folge (Fehlversuch setzt zurück).
    val streak: Int = 0,
    // Zähler für Streak-Feiern; jede Erhöhung löst einen Mini-Konfetti-Burst aus.
    val celebrations: Int = 0,
    // Karten, die gerade wegen eines Fehlversuchs wackeln.
    val shakingIds: Set<Int> = emptySet(),
    // Mit diesem Sieg neu freigeschaltete Monster (für die Gewinn-Anzeige).
    val newlyUnlocked: Set<Int> = emptySet(),
)
