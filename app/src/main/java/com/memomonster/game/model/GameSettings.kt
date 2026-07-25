package com.memomonster.game.model

/**
 * Persistierte Benutzereinstellungen.
 */
data class GameSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    // Schlafenszeit-Erinnerung: Nach mehreren Partien schlägt ein müdes
    // Monster eine Pause vor (Opt-in für Eltern).
    val sleepReminderEnabled: Boolean = false,
    // Tisch-Modus: Beim Spiel zu zweit über Eck steht die Anzeige des zweiten
    // Spielers auf dem Kopf, damit sie ihm zugewandt ist.
    val tableModeEnabled: Boolean = false,
)
