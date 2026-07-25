package com.memomonster.game.model

/**
 * Kodiert eine laufende Partie in bundle-fähige Primitive und wieder zurück.
 * Bewusst frei von Android-Abhängigkeiten, damit der komplette Save-/Restore-
 * Rundlauf mit JVM-Tests abgesichert werden kann.
 *
 * Transiente Felder (Wackeln, Konfettizähler, Spannungsmoment, Hilfe-Zwinkern,
 * neu freigeschaltete Monster, Lupe-Peek) werden absichtlich nicht gesichert –
 * sie gehören zu einer Animation, nicht zum Spielstand.
 */
object GameStateCodec {

    /** Ergebnis einer Wiederherstellung. */
    data class RestoredState(
        val state: GameState,
        val screenName: String,
        /** true, wenn eine vollständige Partie wiederhergestellt werden konnte. */
        val hasGame: Boolean,
    )

    fun save(state: GameState, screenName: String, bundle: StateBundle) {
        bundle.putString(KEY_SCREEN, screenName)
        bundle.putString(KEY_DIFFICULTY, state.difficulty.name)
        bundle.putString(KEY_MODE, state.mode.name)
        bundle.putString(KEY_DECK, state.deck.name)
        bundle.putInt(KEY_MOVES, state.moves)
        bundle.putInt(KEY_ELAPSED, state.elapsedSeconds)
        bundle.putBoolean(KEY_WON, state.isWon)
        bundle.putInt(KEY_STARS, state.starsEarned)
        bundle.putBoolean(KEY_RECORD, state.isNewRecord)
        bundle.putInt(KEY_PLAYER_COUNT, state.playerCount)
        bundle.putInt(KEY_CURRENT_PLAYER, state.currentPlayer)
        bundle.putIntArray(KEY_SCORES, state.playerScores.toIntArray())
        bundle.putIntArray(KEY_AVATARS, state.playerAvatars.toIntArray())
        bundle.putInt(KEY_STREAK, state.streak)
        bundle.putInt(KEY_SEARCH_TARGET, state.searchTargetId ?: NO_TARGET)
        bundle.putInt(KEY_LUPE, state.lupeCharges)
        bundle.putInt(KEY_BLITZ, state.blitzCharges)
        bundle.putInt(KEY_WIRBEL, state.wirbelCharges)
        bundle.putBoolean(KEY_SHAKE_USED, state.shakeUsed)
        bundle.putBoolean(KEY_COOP, state.coop)
        // Karten liegen in id-Reihenfolge (IDs werden beim Mischen als Index vergeben).
        bundle.putIntArray(KEY_MONSTERS, IntArray(state.cards.size) { state.cards[it].monsterId })
        bundle.putBooleanArray(KEY_MATCHED, BooleanArray(state.cards.size) { state.cards[it].isMatched })
        bundle.putIntArray(KEY_VARIANTS, IntArray(state.cards.size) { state.cards[it].faceVariant })
    }

    /**
     * Stellt den Zustand wieder her. Laufende Animations-Jobs existieren nach
     * Prozess-Tod nicht mehr: offene, nicht gefundene Karten kommen zugedreht
     * zurück, eine laufende Partie startet pausiert.
     *
     * Gibt `null` zurück, wenn nicht einmal ein Bildschirm gesichert war, und
     * ein Ergebnis mit `hasGame = false`, wenn die Kartendaten unbrauchbar sind.
     */
    fun restore(bundle: StateBundle): RestoredState? {
        val screenName = bundle.getString(KEY_SCREEN) ?: return null

        val difficulty = Difficulty.entries.firstOrNull { it.name == bundle.getString(KEY_DIFFICULTY) }
        val monsterIds = bundle.getIntArray(KEY_MONSTERS) ?: IntArray(0)
        val matched = bundle.getBooleanArray(KEY_MATCHED) ?: BooleanArray(0)

        if (difficulty == null || monsterIds.isEmpty() || matched.size != monsterIds.size) {
            return RestoredState(GameState(), screenName, hasGame = false)
        }

        val variants = bundle.getIntArray(KEY_VARIANTS)
        val cards = monsterIds.mapIndexed { index, monsterId ->
            Card(
                id = index,
                monsterId = monsterId,
                // Nicht gefundene Karten kommen zugedreht zurück.
                isFaceUp = matched[index],
                isMatched = matched[index],
                faceVariant = variants?.getOrNull(index) ?: (index % 2),
            )
        }

        val won = bundle.getBoolean(KEY_WON) ?: false
        val mode = GameMode.entries.firstOrNull { it.name == bundle.getString(KEY_MODE) } ?: GameMode.CLASSIC
        val deck = DeckType.entries.firstOrNull { it.name == bundle.getString(KEY_DECK) } ?: DeckType.MONSTERS
        val savedTarget = bundle.getInt(KEY_SEARCH_TARGET) ?: NO_TARGET

        val state = GameState(
            cards = cards,
            moves = bundle.getInt(KEY_MOVES) ?: 0,
            isWon = won,
            difficulty = difficulty,
            elapsedSeconds = bundle.getInt(KEY_ELAPSED) ?: 0,
            // Eine laufende Partie wird pausiert fortgesetzt.
            isPaused = !won,
            starsEarned = bundle.getInt(KEY_STARS) ?: 0,
            isNewRecord = bundle.getBoolean(KEY_RECORD) ?: false,
            playerCount = bundle.getInt(KEY_PLAYER_COUNT) ?: 1,
            currentPlayer = bundle.getInt(KEY_CURRENT_PLAYER) ?: 0,
            playerScores = (bundle.getIntArray(KEY_SCORES) ?: intArrayOf(0, 0)).toList(),
            playerAvatars = (bundle.getIntArray(KEY_AVATARS)
                ?: DEFAULT_PLAYER_AVATARS.toIntArray()).toList(),
            streak = bundle.getInt(KEY_STREAK) ?: 0,
            mode = mode,
            deck = deck,
            coop = bundle.getBoolean(KEY_COOP) ?: false,
            searchTargetId = when {
                mode != GameMode.SEARCH || won -> null
                savedTarget >= 0 -> savedTarget
                else -> pickNextSearchTarget(cards)
            },
            lupeCharges = bundle.getInt(KEY_LUPE) ?: 0,
            blitzCharges = bundle.getInt(KEY_BLITZ) ?: 0,
            wirbelCharges = bundle.getInt(KEY_WIRBEL) ?: 0,
            shakeUsed = bundle.getBoolean(KEY_SHAKE_USED) ?: false,
        )
        return RestoredState(state, screenName, hasGame = true)
    }

    private const val NO_TARGET = -1

    const val KEY_SCREEN = "screen"
    private const val KEY_DIFFICULTY = "difficulty"
    private const val KEY_MODE = "mode"
    private const val KEY_DECK = "deck"
    private const val KEY_MOVES = "moves"
    private const val KEY_ELAPSED = "elapsed"
    private const val KEY_WON = "won"
    private const val KEY_STARS = "stars"
    private const val KEY_RECORD = "newRecord"
    private const val KEY_PLAYER_COUNT = "playerCount"
    private const val KEY_CURRENT_PLAYER = "currentPlayer"
    private const val KEY_SCORES = "scores"
    private const val KEY_AVATARS = "avatars"
    private const val KEY_STREAK = "streak"
    private const val KEY_SEARCH_TARGET = "searchTarget"
    private const val KEY_LUPE = "lupeCharges"
    private const val KEY_BLITZ = "blitzCharges"
    private const val KEY_WIRBEL = "wirbelCharges"
    private const val KEY_SHAKE_USED = "shakeUsed"
    private const val KEY_COOP = "coop"
    const val KEY_MONSTERS = "monsterIds"
    private const val KEY_MATCHED = "matched"
    private const val KEY_VARIANTS = "faceVariants"
}
