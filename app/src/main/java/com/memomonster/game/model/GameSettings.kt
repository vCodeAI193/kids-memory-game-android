package com.memomonster.game.model

/**
 * Persistierte Benutzereinstellungen.
 */
data class GameSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
)
