package com.example.game

import android.media.AudioManager
import android.media.ToneGenerator

class SoundEffects {
    private var toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 40)
    } catch (_: RuntimeException) {
        null
    }

    fun playKeyTap() = play(ToneGenerator.TONE_PROP_BEEP, 35)

    fun playInvalid() = play(ToneGenerator.TONE_PROP_NACK, 120)

    fun playHintHigher() = play(ToneGenerator.TONE_SUP_PIP, 90)

    fun playHintLower() = play(ToneGenerator.TONE_PROP_ACK, 90)

    fun playUrgentTick() = play(ToneGenerator.TONE_PROP_BEEP2, 30)

    fun playWin() = play(ToneGenerator.TONE_CDMA_CONFIRM, 240)

    fun playLoss() = play(ToneGenerator.TONE_CDMA_ABBR_INTERCEPT, 280)

    private fun play(toneType: Int, durationMs: Int) {
        try {
            toneGenerator?.startTone(toneType, durationMs)
        } catch (_: RuntimeException) {
            // Audio unavailable on headless or muted device
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: RuntimeException) {
            // Ignore cleanup errors
        } finally {
            toneGenerator = null
        }
    }
}
