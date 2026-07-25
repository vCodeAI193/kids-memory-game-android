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

/** Spielmodi: klassisches Memory, Klang-Memory (nach Gehör), Suchspiel. */
enum class GameMode { CLASSIC, SOUND, SEARCH }

/** Sonder-ID für das selbst gestaltete Monster aus der Monster-Werkstatt. */
const val CUSTOM_MONSTER_ID = 100

/** Vorgabe-Avatare (Monster-IDs) für Spieler 1 und 2 im Pass-and-Play. */
val DEFAULT_PLAYER_AVATARS = listOf(0, 5)

/**
 * Baut ein frisch gemischtes Kartendeck: [Difficulty.pairCount] zufällig
 * gewählte Monstermotive, jedes doppelt, gemischt; die Karten-IDs entsprechen
 * den Listenindizes. Ist [customEnabled] gesetzt, ersetzt das eigene Monster
 * ([CUSTOM_MONSTER_ID]) eines der Motive. Pure Funktion – auch für Unit-Tests.
 */
fun buildShuffledCards(
    difficulty: Difficulty,
    totalMonsters: Int,
    faceUp: Boolean = false,
    customEnabled: Boolean = false,
): List<Card> {
    val monsters = (0 until totalMonsters).shuffled().take(difficulty.pairCount).toMutableList()
    if (customEnabled && monsters.isNotEmpty()) {
        monsters[monsters.indices.random()] = CUSTOM_MONSTER_ID
    }
    return monsters
        .flatMap { monsterId -> listOf(monsterId, monsterId) }
        .shuffled()
        .mapIndexed { index, monsterId ->
            Card(id = index, monsterId = monsterId, isFaceUp = faceUp)
        }
}

/**
 * Spaltenzahl im Querformat: Die Karten verteilen sich auf genau zwei Reihen,
 * damit das ganze Feld ohne Scrollen sichtbar ist (12/16/20 → 6/8/10).
 */
fun landscapeColumns(cardCount: Int): Int = ((cardCount + 1) / 2).coerceAtLeast(1)

/**
 * Wählt das nächste Suchziel im Suchspiel-Modus: ein zufälliges Monster,
 * das noch nicht gefunden wurde; null, wenn alle gefunden sind.
 */
fun pickNextSearchTarget(cards: List<Card>): Int? =
    cards.filter { !it.isMatched }.map { it.monsterId }.distinct().randomOrNull()

/**
 * Sanfte Hilfe für die Jüngsten: Nach drei Fehlversuchen in Folge darf im
 * leichten 1-Spieler-Klassikmodus die Partnerkarte kurz „zwinkern".
 */
fun shouldOfferHint(
    consecutiveMisses: Int,
    mode: GameMode,
    difficulty: Difficulty,
    playerCount: Int,
): Boolean = consecutiveMisses >= 3 &&
    mode == GameMode.CLASSIC &&
    difficulty == Difficulty.EASY &&
    playerCount == 1

/**
 * Nächstes wählbares Spieler-Monster: einen Schritt weiter im Kreis, aber
 * niemals das Monster, das der Mitspieler ([taken]) schon hat. Gibt es keine
 * Alternative, bleibt es beim aktuellen Monster.
 */
fun nextAvatarId(current: Int, taken: Int, totalMonsters: Int): Int {
    if (totalMonsters <= 0) return current
    var next = current.mod(totalMonsters)
    repeat(totalMonsters) {
        next = (next + 1) % totalMonsters
        if (next != taken) return next
    }
    return current
}

/**
 * Joker-Vergabe nach einem Treffer: Serie 3 verdient eine Lupe (max. 2),
 * Serie 5 einen Blitz (max. 1). Gibt (neueLupen, neueBlitze) zurück.
 */
fun jokerChargesAfterMatch(streak: Int, lupe: Int, blitz: Int): Pair<Int, Int> =
    Pair(
        if (streak == 3) (lupe + 1).coerceAtMost(2) else lupe,
        if (streak == 5) (blitz + 1).coerceAtMost(1) else blitz,
    )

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
    // Spielmodus dieser Partie.
    val mode: GameMode = GameMode.CLASSIC,
    // Suchspiel: aktuell gesuchtes Monster (null, wenn nichts zu suchen ist).
    val searchTargetId: Int? = null,
    // Lupe-Joker aktiv: alle verdeckten Karten kurz sichtbar.
    val isPeeking: Boolean = false,
    // Verfügbare Joker-Ladungen (nur 1-Spieler-Klassik).
    val lupeCharges: Int = 0,
    val blitzCharges: Int = 0,
    // Spannungsmoment: beide Karten des laufenden Zugs, kurz bevor sich
    // Treffer oder Fehlversuch entscheidet (leicht herangezoomt).
    val suspenseIds: Set<Int> = emptySet(),
    // Sanfte Hilfe: diese Karte „zwinkert" kurz (pulsiert), ohne sich umzudrehen.
    val hintId: Int? = null,
    // Gewählte Spieler-Monster (Pass-and-Play); Index = Spielerindex.
    val playerAvatars: List<Int> = DEFAULT_PLAYER_AVATARS,
)
