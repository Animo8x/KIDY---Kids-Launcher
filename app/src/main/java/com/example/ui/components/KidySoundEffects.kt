package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object KidySoundEffects {
    private val scope = CoroutineScope(Dispatchers.Default)

    fun playHappyChime(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 45)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
                delay(95)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 110)
                delay(140)
                tg.release()
            }
        }
    }

    fun playPeekBoop(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 45)
                tg.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                delay(140)
                tg.release()
            }
        }
    }

    fun playFridgeOpen(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 42)
                tg.startTone(ToneGenerator.TONE_DTMF_5, 70)
                delay(85)
                tg.startTone(ToneGenerator.TONE_DTMF_9, 90)
                delay(110)
                tg.release()
            }
        }
    }

    fun playEatChomp(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 48)
                tg.startTone(ToneGenerator.TONE_DTMF_3, 60)
                delay(90)
                tg.startTone(ToneGenerator.TONE_DTMF_6, 75)
                delay(110)
                tg.release()
            }
        }
    }

    fun playBubblePop(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 40)
                tg.startTone(ToneGenerator.TONE_DTMF_8, 55)
                delay(75)
                tg.release()
            }
        }
    }

    fun playSplashShower(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 38)
                tg.startTone(ToneGenerator.TONE_DTMF_4, 55)
                delay(65)
                tg.startTone(ToneGenerator.TONE_DTMF_7, 55)
                delay(65)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP, 70)
                delay(90)
                tg.release()
            }
        }
    }

    fun playGamePoint(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 46)
                tg.startTone(ToneGenerator.TONE_DTMF_9, 65)
                delay(75)
                tg.startTone(ToneGenerator.TONE_PROP_BEEP2, 95)
                delay(115)
                tg.release()
            }
        }
    }

    fun playLullabyNote(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 32)
                tg.startTone(ToneGenerator.TONE_DTMF_2, 130)
                delay(160)
                tg.startTone(ToneGenerator.TONE_DTMF_1, 170)
                delay(200)
                tg.release()
            }
        }
    }

    fun playTiredRefusal(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 42)
                tg.startTone(ToneGenerator.TONE_PROP_NACK, 150)
                delay(175)
                tg.release()
            }
        }
    }
}
