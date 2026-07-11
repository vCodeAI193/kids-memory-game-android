package com.memomonster.game.feedback

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Kurze haptische Rückmeldung (Vibration) – z. B. bei einem Treffer.
 * API-26-sicher: nutzt [VibratorManager] ab Android 12, sonst den klassischen
 * [Vibrator]-Systemdienst. Kann über die Einstellungen deaktiviert werden.
 */
class HapticManager(context: Context) {

    var enabled: Boolean = true

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    /** Kurzer, sanfter Impuls für eine positive Rückmeldung. */
    fun tick() {
        if (!enabled) return
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            v.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
        } catch (_: Exception) {
            // ignorieren
        }
    }
}
