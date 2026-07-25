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
    HARD(5, 4),   // 20 Karten
    EXPERT(6, 5); // 30 Karten – „Profi" für ältere Kinder und Tablets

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
 * Spielmodi: klassisches Memory, Klang-Memory (nach Gehör), Suchspiel und
 * Endlos-Modus (gefundene Paare werden sofort ersetzt, die Partie endet nie
 * von selbst).
 */
enum class GameMode { CLASSIC, SOUND, SEARCH, ENDLESS }

/**
 * Kartenmotive: bunte Monster (Standard), Zahlen (Ziffer ↔ Punktemenge) oder
 * Formen (gefüllt ↔ Umriss). Zahlen und Formen sind Lern-Decks; das Paar
 * bleibt immer über die `monsterId` definiert, nur die Darstellung ändert sich.
 */
enum class DeckType { MONSTERS, NUMBERS, SHAPES }

/**
 * Welches Deck in einem Modus wirklich gespielt wird: Zahlen und Formen gibt es
 * nur im Klassikmodus. Im Endlos-Modus rücken laufend neue Motive nach, wodurch
 * sich die Symbolzuordnung mitten in der Partie verschieben würde; im Klang-
 * und Suchspiel geht es ausdrücklich um die Monster.
 */
fun effectiveDeckFor(mode: GameMode, deck: DeckType): DeckType =
    if (mode == GameMode.CLASSIC) deck else DeckType.MONSTERS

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
    favoriteMonsterId: Int? = null,
): List<Card> {
    val monsters = (0 until totalMonsters).shuffled().take(difficulty.pairCount).toMutableList()
    // Die Liste ist bereits gemischt, deshalb genügen feste Plätze: So können
    // sich eigenes Monster und Lieblingsmonster nicht gegenseitig verdrängen.
    var slot = 0
    if (customEnabled && monsters.size > slot) {
        monsters[slot] = CUSTOM_MONSTER_ID
        slot++
    }
    if (favoriteMonsterId != null && monsters.size > slot && favoriteMonsterId !in monsters) {
        monsters[slot] = favoriteMonsterId
    }
    return monsters
        .flatMap { monsterId -> listOf(monsterId to 0, monsterId to 1) }
        .shuffled()
        .mapIndexed { index, (monsterId, variant) ->
            Card(id = index, monsterId = monsterId, isFaceUp = faceUp, faceVariant = variant)
        }
}

/**
 * Spaltenzahl im Querformat: Bis 20 Karten passen zwei Reihen (12/16/20 →
 * 6/8/10); das Profi-Raster mit 30 Karten wird auf drei Reihen à 10 verteilt,
 * damit nichts scrollen muss.
 */
fun landscapeColumns(cardCount: Int): Int =
    if (cardCount > 20) {
        ((cardCount + 2) / 3).coerceAtLeast(1)
    } else {
        ((cardCount + 1) / 2).coerceAtLeast(1)
    }

/**
 * Endlos-Modus: Wählt ein Monster, das gerade nicht auf dem Feld liegt.
 * Bevorzugt wird ein anderes als das gerade gefundene ([replacing]); gibt es
 * keines, bleibt das Monster im Spiel.
 */
fun pickFreshMonster(cards: List<Card>, totalMonsters: Int, replacing: Int): Int? {
    val onBoard = cards.map { it.monsterId }.toSet()
    val fresh = (0 until totalMonsters).filter { it !in onBoard }
    return fresh.randomOrNull() ?: replacing.takeIf { it in 0 until totalMonsters }
}

/**
 * Endlos-Modus: Ersetzt das gefundene Paar durch ein neues Monsterpaar –
 * gleiche Karten-IDs, verdeckt, wieder ungefunden.
 */
fun replaceMatchedPair(cards: List<Card>, monsterId: Int, newMonsterId: Int): List<Card> {
    var variant = 0
    return cards.map { card ->
        if (card.monsterId == monsterId) {
            card.copy(
                monsterId = newMonsterId,
                isFaceUp = false,
                isMatched = false,
                faceVariant = variant++ % 2,
            )
        } else {
            card
        }
    }
}

/**
 * Ordnet jedem Motiv eines Decks einen fortlaufenden Symbolindex zu (0, 1, 2 …),
 * abgeleitet aus den sortierten Monster-IDs. So bekommt im Zahlen-Deck jedes
 * Paar eine eigene Zahl und im Formen-Deck eine eigene Form – ohne Dubletten.
 */
fun symbolIndices(cards: List<Card>): Map<Int, Int> =
    cards.map { it.monsterId }
        .distinct()
        .sorted()
        .withIndex()
        .associate { (index, monsterId) -> monsterId to index }

/**
 * Mischt alle noch verdeckten, ungefundenen Karten neu durch (Wirbel-Joker und
 * Schütteln). Gefundene Paare und gerade aufgedeckte Karten bleiben liegen.
 */
fun shuffleHiddenCards(cards: List<Card>, permutation: (List<Int>) -> List<Int>): List<Card> {
    val movableIds = cards.filter { !it.isMatched && !it.isFaceUp }.map { it.id }
    if (movableIds.size < 2) return cards
    val shuffledIds = permutation(movableIds)
    // Position i der beweglichen Karten bekommt den Inhalt von shuffledIds[i].
    val byId = cards.associateBy { it.id }
    val newContentFor = movableIds.zip(shuffledIds).toMap()
    return cards.map { card ->
        val sourceId = newContentFor[card.id] ?: return@map card
        val source = byId.getValue(sourceId)
        card.copy(monsterId = source.monsterId, faceVariant = source.faceVariant)
    }
}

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
 * Wirbel-Joker: Eine Serie von sieben Treffern lädt einen Wirbel (höchstens 1),
 * der alle verdeckten Karten neu mischt.
 */
fun wirbelChargeAfterMatch(streak: Int, wirbel: Int): Int =
    if (streak == 7) (wirbel + 1).coerceAtMost(1) else wirbel

/**
 * Adaptive Vorschauzeit: Wer schon oft gewonnen hat, bekommt eine kürzere
 * Einprägezeit; wer gerade schwächer gespielt hat, etwas mehr. Bleibt immer
 * zwischen 900 ms und 2600 ms – nie hektisch, nie langweilig.
 *
 * @param gamesWon insgesamt gewonnene Partien
 * @param lastGameStars Sterne der letzten Partie (0 = noch keine gespielt)
 */
fun previewMillisFor(difficulty: Difficulty, gamesWon: Int, lastGameStars: Int): Long {
    // Größere Raster brauchen grundsätzlich länger zum Einprägen.
    val base = 1200L + difficulty.pairCount * 60L
    // Routine verkürzt, aber gedeckelt.
    val experience = (gamesWon.coerceAtMost(20)) * 25L
    // Nach einer schwachen Partie gibt es einen Moment mehr Zeit.
    val support = if (lastGameStars == 1) 300L else 0L
    return (base - experience + support).coerceIn(900L, 2600L)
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
    // Kartenmotive dieser Partie (Monster, Zahlen oder Formen).
    val deck: DeckType = DeckType.MONSTERS,
    // Koop: zu zweit auf ein gemeinsames Konto statt gegeneinander.
    val coop: Boolean = false,
    // Wirbel-Joker: mischt alle verdeckten Karten neu.
    val wirbelCharges: Int = 0,
    // Schütteln zum Mischen ist einmal pro Partie erlaubt.
    val shakeUsed: Boolean = false,
)
