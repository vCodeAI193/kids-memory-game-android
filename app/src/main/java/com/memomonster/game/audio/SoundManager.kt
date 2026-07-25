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
    private val failSoundId = loadSafely(context, R.raw.fail)
    private val voiceSoundId = loadSafely(context, R.raw.voice)

    private fun loadSafely(context: Context, resId: Int): Int =
        try {
            soundPool.load(context, resId, 1)
        } catch (_: Exception) {
            0
        }

    /** Treffer-Sound; [rate] > 1 hebt die Tonhöhe (für Treffer-Serien). */
    fun playMatch(rate: Float = 1f) = play(matchSoundId, rate = rate)
    fun playWin() = play(winSoundId)
    fun playFlip() = play(flipSoundId, volume = 0.6f)
    fun playFail() = play(failSoundId, volume = 0.5f)

    /**
     * „Stimme" eines Monsters beim Aufdecken: dasselbe Sample, aber pro Monster
     * eine andere Tonhöhe über die Abspielrate (16 unterscheidbare Stimmen).
     * [rateShift] hebt die Stimme leicht an – für das Zwillings-Duett beim Treffer.
     */
    fun playVoice(monsterId: Int, rateShift: Float = 0f) =
        play(voiceSoundId, volume = 0.7f, rate = 0.7f + 0.07f * monsterId + rateShift)

    private fun play(soundId: Int, volume: Float = 1f, rate: Float = 1f) {
        if (enabled && soundId != 0) {
            soundPool.play(soundId, volume, volume, 1, 0, rate.coerceIn(0.5f, 2f))
        }
    }

    fun release() {
        soundPool.release()
    }
}
