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
import kotlin.random.Random

/**
 * Synthesizes crisp, authentic wooden chess piece foley sounds (no electronic beeps!).
 * Pre-renders short PCM buffers once for instant zero-lag feedback on drag & drop.
 */
class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var enabled: Boolean = true

    // Pre-rendered tactile wooden foley PCM buffers
    private val movePcm by lazy { renderWoodMove(volume = 0.72f) }
    private val capturePcm by lazy { renderWoodCapture(volume = 0.85f) }
    private val selectPcm by lazy { renderWoodSelect(volume = 0.36f) }
    private val checkPcm by lazy { renderCheckSound(volume = 0.75f) }
    private val errorPcm by lazy { renderSoftError(volume = 0.55f) }
    private val coinPcm by lazy { renderChime(listOf(987.77 to 0, 1318.51 to 55), 140, 0.32f) }
    private val victoryPcm by lazy { renderChime(listOf(523.25 to 0, 659.25 to 95, 783.99 to 190, 1046.5 to 285), 340, 0.38f) }
    private val defeatPcm by lazy { renderChime(listOf(392.0 to 0, 349.23 to 110, 293.66 to 220), 280, 0.34f) }
    private val diceRollPcm by lazy { renderDiceRattle(volume = 0.72f) }
    private val tokenHopPcm by lazy { renderTokenHop(volume = 0.58f) }
    private val ludoSixPcm by lazy { renderChime(listOf(659.25 to 0, 880.0 to 65, 1174.66 to 130), 220, 0.36f) }
    private val ludoCapturePcm by lazy { renderLudoCapture(volume = 0.85f) }
    private val ludoHomePcm by lazy { renderChime(listOf(523.25 to 0, 659.25 to 70, 783.99 to 140, 1046.5 to 210, 1318.51 to 290), 320, 0.4f) }

    /** Pre-renders core wooden foley PCM buffers off the UI thread so the first move has zero stutter. */
    fun warmUp() {
        scope.launch {
            movePcm.size
            capturePcm.size
            selectPcm.size
            checkPcm.size
            errorPcm.size
            diceRollPcm.size
            tokenHopPcm.size
        }
    }

    fun playMove() {
        if (!enabled) return
        playPcm(movePcm)
    }

    fun playCapture() {
        if (!enabled) return
        playPcm(capturePcm)
    }

    fun playSelect() {
        if (!enabled) return
        playPcm(selectPcm)
    }

    fun playCastle() {
        if (!enabled) return
        scope.launch {
            emitRaw(movePcm)
            Thread.sleep(72)
            emitRaw(movePcm)
        }
    }

    fun playCheck() {
        if (!enabled) return
        playPcm(checkPcm)
    }

    fun playError() {
        if (!enabled) return
        playPcm(errorPcm)
    }

    fun playVictory() {
        if (!enabled) return
        playPcm(victoryPcm)
    }

    fun playDefeat() {
        if (!enabled) return
        playPcm(defeatPcm)
    }

    fun playCoin() {
        if (!enabled) return
        playPcm(coinPcm)
    }

    fun playDiceRoll() {
        if (!enabled) return
        playPcm(diceRollPcm)
    }

    fun playTokenHop() {
        if (!enabled) return
        playPcm(tokenHopPcm)
    }

    fun playLudoSix() {
        if (!enabled) return
        playPcm(ludoSixPcm)
    }

    fun playLudoCapture() {
        if (!enabled) return
        playPcm(ludoCapturePcm)
    }

    fun playLudoHome() {
        if (!enabled) return
        playPcm(ludoHomePcm)
    }

    private fun playPcm(pcm: ShortArray) {
        scope.launch { emitRaw(pcm) }
    }

    /**
     * Crisp wooden piece placement:
     * Filtered noise click transient + hollow maple/walnut dual body resonance.
     */
    private fun renderWoodMove(volume: Float): ShortArray {
        val durationMs = 78
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(42)
        var lpState = 0.0
        var prevNoise = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            // Tight 2.5ms woody contact click (band-passed noise burst)
            val rawNoise = rng.nextDouble(-1.0, 1.0)
            val hp = rawNoise - prevNoise * 0.72
            prevNoise = rawNoise
            lpState += 0.45 * (hp - lpState)
            val clickEnv = exp(-t / 0.0028)
            val click = lpState * clickEnv * 1.15

            // Hollow wooden body resonances (Staunton base thock)
            val body1 = sin(2.0 * PI * 195.0 * t + 0.3 * sin(2.0 * PI * 60.0 * t)) * exp(-t / 0.016) * 0.58
            val body2 = sin(2.0 * PI * 475.0 * t) * exp(-t / 0.009) * 0.44
            val body3 = sin(2.0 * PI * 920.0 * t) * exp(-t / 0.0045) * 0.25

            // Fast soft attack so there's zero digital pop
            val attack = (t / 0.0008).coerceIn(0.0, 1.0)
            val mixed = (click + body1 + body2 + body3) * attack * volume
            out[i] = (mixed.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    /**
     * Punchier wooden capture: deeper solid impact + crisp clack double-transient.
     */
    private fun renderWoodCapture(volume: Float): ShortArray {
        val durationMs = 115
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(1337)
        var lpState = 0.0
        var prevNoise = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val rawNoise = rng.nextDouble(-1.0, 1.0)
            val hp = rawNoise - prevNoise * 0.65
            prevNoise = rawNoise
            lpState += 0.52 * (hp - lpState)

            // Primary heavier strike
            val c1 = lpState * exp(-t / 0.0042) * 1.35
            val b1 = sin(2.0 * PI * 158.0 * t) * exp(-t / 0.022) * 0.70
            val b2 = sin(2.0 * PI * 390.0 * t) * exp(-t / 0.012) * 0.52
            val b3 = sin(2.0 * PI * 1120.0 * t) * exp(-t / 0.0055) * 0.34

            // Secondary subtle rattle tap 22ms later
            val t2 = t - 0.022
            val rattle = if (t2 > 0.0) {
                (lpState * exp(-t2 / 0.0025) * 0.55 +
                    sin(2.0 * PI * 540.0 * t2) * exp(-t2 / 0.008) * 0.28)
            } else 0.0

            val attack = (t / 0.0007).coerceIn(0.0, 1.0)
            val mixed = (c1 + b1 + b2 + b3 + rattle) * attack * volume
            out[i] = (mixed.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun renderWoodSelect(volume: Float): ShortArray {
        val durationMs = 28
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val attack = (t / 0.0006).coerceIn(0.0, 1.0)
            val sig = sin(2.0 * PI * 680.0 * t) * exp(-t / 0.0055) * 0.6 +
                sin(2.0 * PI * 1240.0 * t) * exp(-t / 0.003) * 0.3
            out[i] = ((sig * attack * volume).coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun renderCheckSound(volume: Float): ShortArray {
        val durationMs = 175
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val wood = renderWoodMove(0.62f)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val base = if (i < wood.size) wood[i].toDouble() / Short.MAX_VALUE else 0.0
            // Crisp sharp alert chime layered softly over wood knock
            val pingEnv = exp(-t / 0.055)
            val ping = (sin(2.0 * PI * 880.0 * t) * 0.35 + sin(2.0 * PI * 1320.0 * t) * 0.16) * pingEnv
            val mixed = (base + ping * (t / 0.003).coerceIn(0.0, 1.0)) * volume
            out[i] = (mixed.coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun renderSoftError(volume: Float): ShortArray {
        val durationMs = 120
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val e1 = exp(-t / 0.022)
            val t2 = t - 0.048
            val e2 = if (t2 > 0) exp(-t2 / 0.024) else 0.0
            val s = sin(2.0 * PI * 175.0 * t) * e1 + sin(2.0 * PI * 140.0 * maxOf(0.0, t2)) * e2
            out[i] = ((s * 0.45 * volume).coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun renderDiceRattle(volume: Float): ShortArray {
        val durationMs = 290
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(777)
        val knocks = listOf(0.0, 0.045, 0.088, 0.135, 0.188, 0.242)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var mix = 0.0
            for ((idx, k) in knocks.withIndex()) {
                val dt = t - k
                if (dt >= 0.0 && dt < 0.04) {
                    val decay = exp(-dt / 0.0085)
                    val amp = 1.0 - idx * 0.12
                    val noise = rng.nextDouble(-1.0, 1.0) * 0.55
                    val body = sin(2.0 * PI * (680.0 + idx * 75.0) * dt) * 0.45 +
                        sin(2.0 * PI * 1420.0 * dt) * 0.25
                    mix += (noise + body) * decay * amp
                }
            }
            out[i] = ((mix * volume * 0.65).coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun renderTokenHop(volume: Float): ShortArray {
        val durationMs = 58
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t / 0.014)
            val freq = 420.0 + 340.0 * exp(-t / 0.012)
            val sig = (sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * freq * 2.0 * t) * 0.22) * env
            out[i] = ((sig * volume).coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun renderLudoCapture(volume: Float): ShortArray {
        val durationMs = 240
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(901)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val punchEnv = exp(-t / 0.025)
            val punch = rng.nextDouble(-1.0, 1.0) * exp(-t / 0.009) * 0.8 +
                sin(2.0 * PI * 165.0 * t) * punchEnv * 0.75
            val drop = sin(2.0 * PI * (580.0 - 1500.0 * t).coerceAtLeast(120.0) * t) * exp(-t / 0.11) * 0.48
            out[i] = (((punch + drop) * volume * 0.65).coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun renderChime(notes: List<Pair<Double, Int>>, tailMs: Int, volume: Float): ShortArray {
        val lastStart = notes.maxOfOrNull { it.second } ?: 0
        val totalMs = lastStart + tailMs
        val count = (sampleRate * totalMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val tMs = (i * 1000.0) / sampleRate
            var mix = 0.0
            for ((freq, startMs) in notes) {
                val dt = (tMs - startMs) / 1000.0
                if (dt >= 0.0) {
                    val attack = (dt / 0.008).coerceIn(0.0, 1.0)
                    val env = exp(-dt / 0.14) * attack
                    mix += (sin(2.0 * PI * freq * dt) * 0.72 +
                        sin(2.0 * PI * freq * 2.0 * dt) * 0.18 +
                        sin(2.0 * PI * freq * 3.0 * dt) * 0.07) * env
                }
            }
            out[i] = ((mix * volume).coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun emitRaw(buffer: ShortArray) {
        try {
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
            val waitMs = ((buffer.size * 1000L) / sampleRate) + 45L
            Thread.sleep(waitMs)
            track.release()
        } catch (_: Exception) {
            // AudioTrack may be unavailable in headless tests
        }
    }
}
