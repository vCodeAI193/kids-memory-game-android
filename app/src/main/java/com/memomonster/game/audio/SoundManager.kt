package com.memomonster.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.memomonster.game.R

/**
 * Kapselt kurze Soundeffekte über [SoundPool]. Fehlt eine Ressource oder
 * schlägt das Laden fehl, verhält sich der Manager still (keine Abstürze).
 */
class SoundManager(context: Context) {

    // Kann über die Einstellungen stummgeschaltet werden.
    var enabled: Boolean = true

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val matchSoundId = loadSafely(context, R.raw.match)
    private val winSoundId = loadSafely(context, R.raw.win)
    private val flipSoundId = loadSafely(context, R.raw.flip)

    private fun loadSafely(context: Context, resId: Int): Int =
        try {
            soundPool.load(context, resId, 1)
        } catch (_: Exception) {
            0
        }

    fun playMatch() = play(matchSoundId)
    fun playWin() = play(winSoundId)
    fun playFlip() = play(flipSoundId, volume = 0.6f)

    private fun play(soundId: Int, volume: Float = 1f) {
        if (enabled && soundId != 0) {
            soundPool.play(soundId, volume, volume, 1, 0, 1f)
        }
    }

    fun release() {
        soundPool.release()
    }
}
