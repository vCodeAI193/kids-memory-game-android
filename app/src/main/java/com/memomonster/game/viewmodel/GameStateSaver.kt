package com.memomonster.game.viewmodel

import androidx.lifecycle.SavedStateHandle
import com.memomonster.game.model.GameState
import com.memomonster.game.model.GameStateCodec
import com.memomonster.game.model.StateBundle

/**
 * Brücke zwischen dem reinen [GameStateCodec] und dem [SavedStateHandle]:
 * Der Codec entscheidet, *was* gesichert wird (und ist damit vollständig
 * testbar), diese Klasse nur noch, *wohin*.
 */
class GameStateSaver(handle: SavedStateHandle) {

    private val bundle: StateBundle = SavedStateHandleBundle(handle)

    /** Ergebnis einer Wiederherstellung: Zustand + Ziel-Screen. */
    data class Restored(val state: GameState, val screen: Screen)

    fun save(state: GameState, screen: Screen) {
        GameStateCodec.save(state, screen.name, bundle)
    }

    /**
     * Stellt nach Prozess-Tod wieder her. Ohne brauchbare Partie-Daten wird nur
     * die Navigation wiederhergestellt; Spiel- und Gewinnbildschirm fallen dann
     * auf den Startbildschirm zurück.
     */
    fun restore(): Restored? {
        val restored = GameStateCodec.restore(bundle) ?: return null
        val screen = Screen.entries.firstOrNull { it.name == restored.screenName } ?: return null
        if (!restored.hasGame && (screen == Screen.GAME || screen == Screen.WIN)) return null
        return Restored(restored.state, screen)
    }
}

/** [StateBundle] auf Basis des `SavedStateHandle`. */
private class SavedStateHandleBundle(private val handle: SavedStateHandle) : StateBundle {

    override fun putInt(key: String, value: Int) {
        handle[key] = value
    }

    override fun putBoolean(key: String, value: Boolean) {
        handle[key] = value
    }

    override fun putString(key: String, value: String) {
        handle[key] = value
    }

    override fun putIntArray(key: String, value: IntArray) {
        handle[key] = value
    }

    override fun putBooleanArray(key: String, value: BooleanArray) {
        handle[key] = value
    }

    override fun getInt(key: String): Int? = handle[key]
    override fun getBoolean(key: String): Boolean? = handle[key]
    override fun getString(key: String): String? = handle[key]
    override fun getIntArray(key: String): IntArray? = handle[key]
    override fun getBooleanArray(key: String): BooleanArray? = handle[key]
}
