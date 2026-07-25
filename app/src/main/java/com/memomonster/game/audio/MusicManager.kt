package com.memomonster.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.memomonster.game.R

/**
 * Verwaltet die geloopte Hintergrundmusik über [MediaPlayer].
 *
 * Der tatsächliche Wiedergabestatus ergibt sich aus zwei Faktoren:
 * - [enabled]: Einstellung „Musik an/aus"
 * - [foreground]: App im Vordergrund (Lifecycle)
 *
 * Nur wenn beides zutrifft, spielt die Musik. Fehlt die Ressource oder schlägt
 * die Initialisierung fehl, verhält sich der Manager still.
 */
class MusicManager(private val context: Context) {

    private var player: MediaPlayer? = null

    private var enabled: Boolean = true
    private var foreground: Boolean = false

    private fun ensurePlayer(): MediaPlayer? {
        if (player == null) {
            player = try {
                // Als Musik deklarieren: Lautstärke und Routing folgen dann
                // dem Medien-Regler statt dem Benachrichtigungskanal.
                val attributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                MediaPlayer.create(context, R.raw.music, attributes, 0)?.apply {
                    isLooping = true
                    setVolume(0.4f, 0.4f)
                }
            } catch (_: Exception) {
                null
            }
        }
        return player
    }

    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
        apply()
    }

    fun setForeground(foreground: Boolean) {
        this.foreground = foreground
        apply()
    }

    private fun apply() {
        val shouldPlay = enabled && foreground
        try {
            if (shouldPlay) {
                val p = ensurePlayer() ?: return
                if (!p.isPlaying) p.start()
            } else {
                val p = player ?: return
                if (p.isPlaying) p.pause()
            }
        } catch (_: IllegalStateException) {
            // Player in ungültigem Zustand -> zurücksetzen.
            release()
        }
    }

    fun release() {
        try {
            player?.release()
        } catch (_: Exception) {
            // ignorieren
        }
        player = null
    }
}
