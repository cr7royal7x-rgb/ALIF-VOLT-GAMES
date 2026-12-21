package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    fun playMove() {
        if (!enabled) return
        playTone(freqStart = 320.0, freqEnd = 180.0, durationMs = 55, volume = 0.25f)
    }

    fun playCapture() {
        if (!enabled) return
        playTone(freqStart = 220.0, freqEnd = 90.0, durationMs = 95, volume = 0.35f)
    }

    fun playCastle() {
        if (!enabled) return
        scope.launch {
            emitPcm(300.0, 170.0, 48, 0.24f)
            Thread.sleep(65)
            emitPcm(380.0, 210.0, 52, 0.26f)
        }
    }

    fun playCheck() {
        if (!enabled) return
        scope.launch {
            emitPcm(620.0, 590.0, 90, 0.26f)
            Thread.sleep(25)
            emitPcm(840.0, 780.0, 120, 0.24f)
        }
    }

    fun playVictory() {
        if (!enabled) return
        scope.launch {
            emitPcm(523.25, 523.25, 110, 0.26f)
            Thread.sleep(20)
            emitPcm(659.25, 659.25, 110, 0.28f)
            Thread.sleep(20)
            emitPcm(783.99, 783.99, 210, 0.30f)
        }
    }

    fun playDefeat() {
        if (!enabled) return
        scope.launch {
            emitPcm(392.0, 340.0, 140, 0.24f)
            Thread.sleep(20)
            emitPcm(293.66, 220.0, 240, 0.24f)
        }
    }

    fun playCoin() {
        if (!enabled) return
        scope.launch {
            emitPcm(980.0, 980.0, 60, 0.2f)
            Thread.sleep(15)
            emitPcm(1320.0, 1320.0, 95, 0.22f)
        }
    }

    private fun playTone(freqStart: Double, freqEnd: Double, durationMs: Int, volume: Float) {
        scope.launch {
            emitPcm(freqStart, freqEnd, durationMs, volume)
        }
    }

    private fun emitPcm(freqStart: Double, freqEnd: Double, durationMs: Int, volume: Float) {
        try {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val buffer = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val freq = freqStart + (freqEnd - freqStart) * t
                val envelope = exp(-4.8 * t)
                phase += (2.0 * PI * freq) / sampleRate
                val sample = sin(phase) * envelope * volume * Short.MAX_VALUE
                buffer[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep((durationMs + 40).toLong())
            track.release()
        } catch (_: Exception) {
            // AudioTrack may be unavailable in headless tests
        }
    }
}
