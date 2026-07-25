package com.memomonster.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.memomonster.game.model.DEFAULT_PLAYER_AVATARS
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameSettings
import com.memomonster.game.model.GameStats
import com.memomonster.game.model.Highscore
import com.memomonster.game.model.MonsterSpec
import com.memomonster.game.model.updateDayStreak
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Eine einzige DataStore-Instanz für Einstellungen und Bestwerte.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "memo_monster")

/**
 * Persistiert Einstellungen und Bestwerte über Jetpack DataStore (Preferences).
 * Es wird bewusst nur ein Store verwendet, damit es keine Konflikte gibt.
 */
class GameRepository(context: Context) {

    private val store = context.applicationContext.dataStore

    // --- Einstellungen -------------------------------------------------------

    private val soundKey = booleanPreferencesKey("sound_enabled")
    private val musicKey = booleanPreferencesKey("music_enabled")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")
    private val sleepReminderKey = booleanPreferencesKey("sleep_reminder_enabled")
    private val tableModeKey = booleanPreferencesKey("table_mode_enabled")
    private val reducedMotionKey = booleanPreferencesKey("reduced_motion")
    private val highContrastKey = booleanPreferencesKey("high_contrast")
    private val parentLockKey = booleanPreferencesKey("parent_lock")
    private val languageKey = stringPreferencesKey("language")

    val settingsFlow: Flow<GameSettings> = store.data.map { prefs ->
        GameSettings(
            soundEnabled = prefs[soundKey] ?: true,
            musicEnabled = prefs[musicKey] ?: true,
            hapticsEnabled = prefs[hapticsKey] ?: true,
            sleepReminderEnabled = prefs[sleepReminderKey] ?: false,
            tableModeEnabled = prefs[tableModeKey] ?: false,
            reducedMotion = prefs[reducedMotionKey] ?: false,
            highContrast = prefs[highContrastKey] ?: false,
            parentLockEnabled = prefs[parentLockKey] ?: false,
            language = prefs[languageKey] ?: "",
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        store.edit { it[soundKey] = enabled }
    }

    suspend fun setMusicEnabled(enabled: Boolean) {
        store.edit { it[musicKey] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        store.edit { it[hapticsKey] = enabled }
    }

    suspend fun setSleepReminderEnabled(enabled: Boolean) {
        store.edit { it[sleepReminderKey] = enabled }
    }

    suspend fun setTableModeEnabled(enabled: Boolean) {
        store.edit { it[tableModeKey] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        store.edit { it[reducedMotionKey] = enabled }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        store.edit { it[highContrastKey] = enabled }
    }

    suspend fun setParentLockEnabled(enabled: Boolean) {
        store.edit { it[parentLockKey] = enabled }
    }

    /** Sprache: leer = Systemsprache, sonst ein Sprachcode wie "de" oder "en". */
    suspend fun setLanguage(language: String) {
        store.edit { it[languageKey] = language }
    }

    // --- Spieler-Avatare (Pass-and-Play) --------------------------------------

    private val avatar1Key = intPreferencesKey("player_avatar_1")
    private val avatar2Key = intPreferencesKey("player_avatar_2")

    /** Gewählte Spieler-Monster; fällt auf [DEFAULT_PLAYER_AVATARS] zurück. */
    val playerAvatarsFlow: Flow<List<Int>> = store.data.map { prefs ->
        listOf(
            prefs[avatar1Key] ?: DEFAULT_PLAYER_AVATARS[0],
            prefs[avatar2Key] ?: DEFAULT_PLAYER_AVATARS[1],
        )
    }

    suspend fun setPlayerAvatar(playerIndex: Int, monsterId: Int) {
        val key = if (playerIndex == 0) avatar1Key else avatar2Key
        store.edit { it[key] = monsterId }
    }

    // --- Kartenrücken-Theme ----------------------------------------------------

    private val themeKey = intPreferencesKey("card_theme")

    val selectedThemeFlow: Flow<Int> = store.data.map { it[themeKey] ?: 0 }

    suspend fun setCardTheme(theme: Int) {
        store.edit { it[themeKey] = theme }
    }

    // --- Tutorial ----------------------------------------------------------------

    private val tutorialKey = booleanPreferencesKey("tutorial_seen")

    val tutorialSeenFlow: Flow<Boolean> = store.data.map { it[tutorialKey] ?: false }

    suspend fun setTutorialSeen() {
        store.edit { it[tutorialKey] = true }
    }

    // --- Monster-Werkstatt (eigenes Monster) ---------------------------------

    private val customCreatedKey = booleanPreferencesKey("custom_created")
    private val customColorKey = intPreferencesKey("custom_color")
    private val customShapeKey = intPreferencesKey("custom_shape")
    private val customVariantKey = intPreferencesKey("custom_variant")
    private val customEyesKey = intPreferencesKey("custom_eyes")

    /** Das selbst gestaltete Monster; null, solange noch keines gespeichert wurde. */
    val customMonsterFlow: Flow<MonsterSpec?> = store.data.map { prefs ->
        if (prefs[customCreatedKey] == true) {
            MonsterSpec(
                colorIndex = prefs[customColorKey] ?: 0,
                bodyShape = prefs[customShapeKey] ?: 0,
                variant = prefs[customVariantKey] ?: 0,
                eyeCount = prefs[customEyesKey] ?: 2,
            )
        } else {
            null
        }
    }

    suspend fun saveCustomMonster(spec: MonsterSpec) {
        store.edit { prefs ->
            prefs[customCreatedKey] = true
            prefs[customColorKey] = spec.colorIndex
            prefs[customShapeKey] = spec.bodyShape
            prefs[customVariantKey] = spec.variant
            prefs[customEyesKey] = spec.eyeCount
        }
    }

    // --- Lieblingsmonster, Fundzähler, Sticker, Tagesaufgabe ------------------

    private val favoriteKey = intPreferencesKey("favorite_monster")
    private val stickersKey = stringSetPreferencesKey("stickers")
    private val dailyDayKey = longPreferencesKey("daily_day")
    private val dailyProgressKey = intPreferencesKey("daily_progress")

    private fun findCountKey(monsterId: Int) = intPreferencesKey("finds_$monsterId")

    /** Markiertes Lieblingsmonster; null, solange keines gewählt wurde. */
    val favoriteMonsterFlow: Flow<Int?> = store.data.map { prefs ->
        prefs[favoriteKey]?.takeIf { it >= 0 }
    }

    /** Setzt oder entfernt das Lieblingsmonster (nochmal tippen = abwählen). */
    suspend fun toggleFavoriteMonster(monsterId: Int) {
        store.edit { prefs ->
            prefs[favoriteKey] = if (prefs[favoriteKey] == monsterId) -1 else monsterId
        }
    }

    /** Wie oft jedes Monster bisher gefunden wurde. */
    val findCountsFlow: Flow<Map<Int, Int>> = store.data.map { prefs ->
        prefs.asMap()
            .mapNotNull { (key, value) ->
                val id = key.name.removePrefix("finds_").toIntOrNull()
                if (key.name.startsWith("finds_") && id != null && value is Int) id to value else null
            }
            .toMap()
    }

    /** Zählt einen Fund (ein aufgelöstes Paar) für das jeweilige Monster. */
    suspend fun recordMonsterFound(monsterId: Int) {
        val key = findCountKey(monsterId)
        store.edit { it[key] = (it[key] ?: 0) + 1 }
    }

    /** Bisher verdiente Sticker. */
    val stickersFlow: Flow<Set<Int>> = store.data.map { prefs ->
        (prefs[stickersKey] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
    }

    /** Fortschritt der Tagesaufgabe des Tages [epochDay]. */
    fun dailyProgressFlow(epochDay: Long): Flow<Int> = store.data.map { prefs ->
        if (prefs[dailyDayKey] == epochDay) prefs[dailyProgressKey] ?: 0 else 0
    }

    /**
     * Schreibt den Fortschritt der Tagesaufgabe fort und vergibt bei Abschluss
     * den zugehörigen Sticker. Ein Tageswechsel setzt den Fortschritt zurück.
     */
    suspend fun updateDailyProgress(epochDay: Long, progress: Int, done: Boolean, stickerId: Int) {
        store.edit { prefs ->
            prefs[dailyDayKey] = epochDay
            prefs[dailyProgressKey] = progress
            if (done) {
                val current = prefs[stickersKey] ?: emptySet()
                prefs[stickersKey] = current + stickerId.toString()
            }
        }
    }

    // --- Statistiken ---------------------------------------------------------

    private val gamesStartedKey = intPreferencesKey("stat_games_started")
    private val gamesWonKey = intPreferencesKey("stat_games_won")
    private val winsEasyKey = intPreferencesKey("stat_wins_easy")
    private val winsMediumKey = intPreferencesKey("stat_wins_medium")
    private val winsHardKey = intPreferencesKey("stat_wins_hard")
    private val winsExpertKey = intPreferencesKey("stat_wins_expert")
    private val perfectWinsKey = intPreferencesKey("stat_perfect_wins")
    private val twoPlayerWinsKey = intPreferencesKey("stat_two_player_wins")
    private val fastestWinKey = intPreferencesKey("stat_fastest_win_seconds")
    private val totalStarsKey = intPreferencesKey("stat_total_stars")
    private val lastStarsKey = intPreferencesKey("stat_last_stars")
    private val dayStreakKey = intPreferencesKey("stat_day_streak")
    private val lastPlayedDayKey = longPreferencesKey("stat_last_played_day")
    private val bestEndlessKey = intPreferencesKey("stat_best_endless")

    val statsFlow: Flow<GameStats> = store.data.map { prefs ->
        GameStats(
            gamesStarted = prefs[gamesStartedKey] ?: 0,
            gamesWon = prefs[gamesWonKey] ?: 0,
            winsEasy = prefs[winsEasyKey] ?: 0,
            winsMedium = prefs[winsMediumKey] ?: 0,
            winsHard = prefs[winsHardKey] ?: 0,
            winsExpert = prefs[winsExpertKey] ?: 0,
            perfectWins = prefs[perfectWinsKey] ?: 0,
            twoPlayerWins = prefs[twoPlayerWinsKey] ?: 0,
            fastestWinSeconds = prefs[fastestWinKey] ?: 0,
            totalStars = prefs[totalStarsKey] ?: 0,
            lastGameStars = prefs[lastStarsKey] ?: 0,
            dayStreak = prefs[dayStreakKey] ?: 0,
            bestEndlessPairs = prefs[bestEndlessKey] ?: 0,
            stickerCount = (prefs[stickersKey] ?: emptySet()).size,
        )
    }

    /**
     * Erfasst einen Spielstart und schreibt die Spieltage-Serie fort.
     * [today] kommt als Kalendertag von außen, damit die Logik testbar bleibt.
     */
    suspend fun recordGameStarted(today: Long) {
        store.edit { prefs ->
            prefs[gamesStartedKey] = (prefs[gamesStartedKey] ?: 0) + 1
            val last = prefs[lastPlayedDayKey] ?: -1L
            prefs[dayStreakKey] = updateDayStreak(last, today, prefs[dayStreakKey] ?: 0)
            prefs[lastPlayedDayKey] = today
        }
    }

    /** Endlos-Modus: Bestwert der gefundenen Paare festhalten. */
    suspend fun submitEndlessResult(pairs: Int) {
        store.edit { prefs ->
            if (pairs > (prefs[bestEndlessKey] ?: 0)) prefs[bestEndlessKey] = pairs
        }
    }

    /**
     * Setzt den Spielfortschritt zurück: Bestwerte, Statistiken, Sammelalbum
     * und Theme-Wahl. Einstellungen (Ton/Musik/Haptik) und der Tutorial-Status
     * bleiben bewusst erhalten.
     */
    suspend fun resetProgress() {
        store.edit { prefs ->
            Difficulty.entries.forEach { d ->
                prefs.remove(movesKey(d))
                prefs.remove(secondsKey(d))
                prefs.remove(starsKey(d))
            }
            prefs.remove(unlockedKey)
            prefs.remove(themeKey)
            prefs.remove(gamesStartedKey)
            prefs.remove(gamesWonKey)
            prefs.remove(winsEasyKey)
            prefs.remove(winsMediumKey)
            prefs.remove(winsHardKey)
            prefs.remove(winsExpertKey)
            prefs.remove(perfectWinsKey)
            prefs.remove(twoPlayerWinsKey)
            prefs.remove(fastestWinKey)
            prefs.remove(totalStarsKey)
            prefs.remove(lastStarsKey)
            prefs.remove(dayStreakKey)
            prefs.remove(lastPlayedDayKey)
            prefs.remove(bestEndlessKey)
            prefs.remove(stickersKey)
            prefs.remove(dailyDayKey)
            prefs.remove(dailyProgressKey)
            prefs.remove(favoriteKey)
            // Fundzähler aller Monster (inklusive eigenem Monster).
            prefs.asMap().keys
                .map { it.name }
                .filter { it.startsWith("finds_") }
                .forEach { prefs.remove(intPreferencesKey(it)) }
        }
    }

    /** Erfasst einen Sieg mit allen abgeleiteten Zählern in einem Schreibvorgang. */
    suspend fun recordWin(difficulty: Difficulty, playerCount: Int, seconds: Int, stars: Int) {
        store.edit { prefs ->
            prefs[gamesWonKey] = (prefs[gamesWonKey] ?: 0) + 1
            val diffKey = when (difficulty) {
                Difficulty.EASY -> winsEasyKey
                Difficulty.MEDIUM -> winsMediumKey
                Difficulty.HARD -> winsHardKey
                Difficulty.EXPERT -> winsExpertKey
            }
            prefs[diffKey] = (prefs[diffKey] ?: 0) + 1
            if (playerCount == 2) {
                prefs[twoPlayerWinsKey] = (prefs[twoPlayerWinsKey] ?: 0) + 1
            } else {
                // Sterne und Bestzeit gelten nur für den 1-Spieler-Modus.
                if (stars >= 3) {
                    prefs[perfectWinsKey] = (prefs[perfectWinsKey] ?: 0) + 1
                }
                // Sternenkonto: alle je erspielten Sterne summieren sich.
                prefs[totalStarsKey] = (prefs[totalStarsKey] ?: 0) + stars
                prefs[lastStarsKey] = stars
                val fastest = prefs[fastestWinKey] ?: 0
                if (seconds > 0 && (fastest == 0 || seconds < fastest)) {
                    prefs[fastestWinKey] = seconds
                }
            }
        }
    }

    // --- Sammelalbum ---------------------------------------------------------

    private val unlockedKey = stringSetPreferencesKey("unlocked_monsters")

    /** IDs aller bisher freigeschalteten Monster. */
    val unlockedMonstersFlow: Flow<Set<Int>> = store.data.map { prefs ->
        (prefs[unlockedKey] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet()
    }

    /** Schaltet die übergebenen Monster dauerhaft frei (bereits bekannte bleiben erhalten). */
    suspend fun unlockMonsters(ids: Set<Int>) {
        if (ids.isEmpty()) return
        store.edit { prefs ->
            val current = prefs[unlockedKey] ?: emptySet()
            prefs[unlockedKey] = current + ids.map { it.toString() }
        }
    }

    // --- Bestwerte -----------------------------------------------------------

    private fun movesKey(d: Difficulty) = intPreferencesKey("best_moves_${d.name}")
    private fun secondsKey(d: Difficulty) = intPreferencesKey("best_seconds_${d.name}")
    private fun starsKey(d: Difficulty) = intPreferencesKey("best_stars_${d.name}")

    val highscoresFlow: Flow<Map<Difficulty, Highscore>> = store.data.map { prefs ->
        Difficulty.entries.associateWith { d ->
            Highscore(
                bestMoves = prefs[movesKey(d)] ?: 0,
                bestSeconds = prefs[secondsKey(d)] ?: 0,
                bestStars = prefs[starsKey(d)] ?: 0,
            )
        }
    }

    /**
     * Trägt ein Ergebnis ein, sofern es besser ist als der bisherige Bestwert
     * (weniger Züge; bei Gleichstand kürzere Zeit). Gibt zurück, ob ein neuer
     * Rekord erzielt wurde.
     */
    suspend fun submitResult(
        difficulty: Difficulty,
        moves: Int,
        seconds: Int,
        stars: Int,
    ): Boolean {
        val prefs = store.data.first()
        val previous = Highscore(
            bestMoves = prefs[movesKey(difficulty)] ?: 0,
            bestSeconds = prefs[secondsKey(difficulty)] ?: 0,
        )
        val isNewRecord = previous.isImprovedBy(moves, seconds)

        if (isNewRecord) {
            store.edit {
                it[movesKey(difficulty)] = moves
                it[secondsKey(difficulty)] = seconds
                // Beste Sterne separat maximieren.
                val prevStars = it[starsKey(difficulty)] ?: 0
                it[starsKey(difficulty)] = maxOf(prevStars, stars)
            }
        }
        return isNewRecord
    }
}
