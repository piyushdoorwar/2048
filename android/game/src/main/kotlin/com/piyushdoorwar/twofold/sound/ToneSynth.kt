package com.piyushdoorwar.twofold.sound

import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

enum class Wave { SINE, TRIANGLE, SQUARE, SAWTOOTH }

/** One tone, as in the web game's `playSingleTone(freq, duration, type, start, gain)`. */
data class Note(
    val freqHz: Double,
    val startMs: Int,
    val durationMs: Int,
    val wave: Wave,
    val gain: Double,
)

/** AU-01: renders notes to 16-bit mono PCM at unit volume. The player applies the user's volume. */
object ToneSynth {
    const val SAMPLE_RATE = 44_100
    private const val ATTACK_S = 0.01
    private const val TAIL_S = 0.01
    private const val FLOOR = 0.0001
    private const val HEADROOM = 0.8

    fun render(notes: List<Note>, sampleRate: Int = SAMPLE_RATE): ShortArray {
        if (notes.isEmpty()) return ShortArray(0)
        val endS = notes.maxOf { (it.startMs + it.durationMs) / 1000.0 + TAIL_S }
        val mix = DoubleArray((endS * sampleRate).roundToInt())
        for (note in notes) {
            val start = (note.startMs / 1000.0 * sampleRate).roundToInt()
            val dur = note.durationMs / 1000.0
            val length = ((dur + TAIL_S) * sampleRate).roundToInt()
            for (i in 0 until length) {
                val idx = start + i
                if (idx >= mix.size) break
                val t = i.toDouble() / sampleRate
                mix[idx] += oscillator(note.wave, note.freqHz * t) * envelope(t, dur, note.gain)
            }
        }
        return ShortArray(mix.size) { i ->
            (mix[i] * HEADROOM).coerceIn(-1.0, 1.0).times(Short.MAX_VALUE).roundToInt().toShort()
        }
    }

    /** Exponential ramps like the web game's gain node: up in 10 ms, down to silence at [dur]. */
    internal fun envelope(t: Double, dur: Double, gain: Double): Double = when {
        t < 0 -> 0.0
        t < ATTACK_S -> FLOOR * (gain / FLOOR).pow(t / ATTACK_S)
        t < dur -> gain * (FLOOR / gain).pow((t - ATTACK_S) / (dur - ATTACK_S).coerceAtLeast(1e-6))
        else -> 0.0
    }

    internal fun oscillator(wave: Wave, cycles: Double): Double {
        val p = cycles - floor(cycles)
        return when (wave) {
            Wave.SINE -> sin(2 * PI * p)
            Wave.SQUARE -> if (p < 0.5) 1.0 else -1.0
            Wave.SAWTOOTH -> 2 * p - 1
            Wave.TRIANGLE -> if (p < 0.5) 4 * p - 1 else 3 - 4 * p
        }
    }
}
