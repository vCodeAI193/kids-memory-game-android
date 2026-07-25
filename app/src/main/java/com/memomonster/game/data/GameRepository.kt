package com.memomonster.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.memomonster.game.model.DEFAULT_PLAYER_AVATARS
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameSettings
import com.memomonster.game.model.GameStats
import com.memomonster.game.model.Highscore
import com.memomonster.game.model.MonsterSpec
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

    val settingsFlow: Flow<GameSettings> = store.data.map { prefs ->
        GameSettings(
            soundEnabled = prefs[soundKey] ?: true,
            musicEnabled = prefs[musicKey] ?: true,
            hapticsEnabled = prefs[hapticsKey] ?: true,
            sleepReminderEnabled = prefs[sleepReminderKey] ?: false,
            tableModeEnabled = prefs[tableModeKey] ?: false,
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

    // --- Statistiken ---------------------------------------------------------

    private val gamesStartedKey = intPreferencesKey("stat_games_started")
    private val gamesWonKey = intPreferencesKey("stat_games_won")
    private val winsEasyKey = intPreferencesKey("stat_wins_easy")
    private val winsMediumKey = intPreferencesKey("stat_wins_medium")
    private val winsHardKey = intPreferencesKey("stat_wins_hard")
    private val perfectWinsKey = intPreferencesKey("stat_perfect_wins")
    private val twoPlayerWinsKey = intPreferencesKey("stat_two_player_wins")
    private val fastestWinKey = intPreferencesKey("stat_fastest_win_seconds")

    val statsFlow: Flow<GameStats> = store.data.map { prefs ->
        GameStats(
            gamesStarted = prefs[gamesStartedKey] ?: 0,
            gamesWon = prefs[gamesWonKey] ?: 0,
            winsEasy = prefs[winsEasyKey] ?: 0,
            winsMedium = prefs[winsMediumKey] ?: 0,
            winsHard = prefs[winsHardKey] ?: 0,
            perfectWins = prefs[perfectWinsKey] ?: 0,
            twoPlayerWins = prefs[twoPlayerWinsKey] ?: 0,
            fastestWinSeconds = prefs[fastestWinKey] ?: 0,
        )
    }

    suspend fun recordGameStarted() {
        store.edit { it[gamesStartedKey] = (it[gamesStartedKey] ?: 0) + 1 }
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
            prefs.remove(perfectWinsKey)
            prefs.remove(twoPlayerWinsKey)
            prefs.remove(fastestWinKey)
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
            }
            prefs[diffKey] = (prefs[diffKey] ?: 0) + 1
            if (playerCount == 2) {
                prefs[twoPlayerWinsKey] = (prefs[twoPlayerWinsKey] ?: 0) + 1
            } else {
                // Sterne und Bestzeit gelten nur für den 1-Spieler-Modus.
                if (stars >= 3) {
                    prefs[perfectWinsKey] = (prefs[perfectWinsKey] ?: 0) + 1
                }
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
