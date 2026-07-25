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
    // Reduzierte Bewegung: Dauer-Animationen (Hüpfen, Pulsieren, Parade,
    // Konfetti) bleiben aus – hilfreich bei Reizempfindlichkeit.
    val reducedMotion: Boolean = false,
    // Hoher Kontrast: kräftigere Ränder auf Karten und Kacheln.
    val highContrast: Boolean = false,
    // Eltern-Schloss: Die Einstellungen fragen zuerst eine Rechenaufgabe ab.
    val parentLockEnabled: Boolean = false,
    // Sprache: leer = Systemsprache, sonst "de" oder "en".
    val language: String = "",
)
