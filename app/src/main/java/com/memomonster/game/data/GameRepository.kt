package com.memomonster.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.memomonster.game.model.Difficulty
import com.memomonster.game.model.GameSettings
import com.memomonster.game.model.Highscore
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

    val settingsFlow: Flow<GameSettings> = store.data.map { prefs ->
        GameSettings(
            soundEnabled = prefs[soundKey] ?: true,
            musicEnabled = prefs[musicKey] ?: true,
            hapticsEnabled = prefs[hapticsKey] ?: true,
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
        val prevMoves = prefs[movesKey(difficulty)] ?: 0
        val prevSeconds = prefs[secondsKey(difficulty)] ?: 0

        val isFirst = prevMoves == 0
        val fewerMoves = moves < prevMoves
        val sameMovesFaster = moves == prevMoves && seconds < prevSeconds
        val isNewRecord = isFirst || fewerMoves || sameMovesFaster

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
