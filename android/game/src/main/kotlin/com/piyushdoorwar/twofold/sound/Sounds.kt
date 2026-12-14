package com.piyushdoorwar.twofold.sound

import com.piyushdoorwar.twofold.game.MoveOutcome

/** AU-01: the web game's sound table (`SOUNDS` in scripts.js), as notes. */
enum class GameSound(val notes: List<Note>) {
    MOVE(tone(280.0, 60, Wave.SINE, 0.3)),
    SPAWN(tone(400.0, 80, Wave.TRIANGLE, 0.25)),
    MERGE_2(tone(440.0, 100, Wave.SINE, 0.5)),
    MERGE_4(tone(494.0, 100, Wave.SINE, 0.5)),
    MERGE_8(tone(554.0, 110, Wave.SINE, 0.55)),
    MERGE_16(tone(622.0, 110, Wave.SINE, 0.55)),
    MERGE_32(tone(698.0, 120, Wave.SINE, 0.6)),
    MERGE_64(tone(784.0, 120, Wave.SINE, 0.6)),
    MERGE_128(tone(880.0, 130, Wave.SINE, 0.65)),
    MERGE_256(tone(988.0, 130, Wave.SINE, 0.65)),
    MERGE_512(tone(1108.0, 140, Wave.SINE, 0.7)),
    MERGE_1024(tone(1244.0, 150, Wave.SINE, 0.7)),
    MERGE_2048(tone(1397.0, 180, Wave.TRIANGLE, 0.8)),
    INVALID(tone(180.0, 120, Wave.SAWTOOTH, 0.4)),
    UNDO(sequence(listOf(880.0, 740.0, 622.0), stepMs = 40, durationMs = 60, Wave.SINE, 0.3)),
    NEW_GAME(sequence(listOf(392.0, 494.0, 587.0), stepMs = 80, durationMs = 120, Wave.TRIANGLE, 0.35)),
    MILESTONE_512(sequence(listOf(523.0, 659.0, 784.0), stepMs = 100, durationMs = 250, Wave.SINE, 0.4)),
    MILESTONE_1024(sequence(listOf(587.0, 740.0, 880.0), stepMs = 100, durationMs = 250, Wave.SINE, 0.4)),
    MILESTONE_2048(sequence(listOf(659.0, 831.0, 988.0, 1175.0), stepMs = 100, durationMs = 250, Wave.SINE, 0.4)),
    WIN(sequence(listOf(523.0, 659.0, 784.0, 1047.0, 1319.0), stepMs = 90, durationMs = 350, Wave.SINE, 0.35)),
    GAME_OVER(sequence(listOf(440.0, 392.0, 349.0, 294.0, 262.0), stepMs = 110, durationMs = 180, Wave.TRIANGLE, 0.35)),
    COMBO_2(tone(1320.0, 80, Wave.SQUARE, 0.3)),
    COMBO_3(tone(1480.0, 90, Wave.SQUARE, 0.35)),
    COMBO_4(tone(1660.0, 100, Wave.SQUARE, 0.4)),
    ;

    companion object {
        /** The web game falls back to the merge2 tone for values without their own entry. */
        fun merge(value: Int): GameSound = when (value) {
            4 -> MERGE_4
            8 -> MERGE_8
            16 -> MERGE_16
            32 -> MERGE_32
            64 -> MERGE_64
            128 -> MERGE_128
            256 -> MERGE_256
            512 -> MERGE_512
            1024 -> MERGE_1024
            2048 -> MERGE_2048
            else -> MERGE_2
        }

        fun milestone(value: Int): GameSound? = when (value) {
            512 -> MILESTONE_512
            1024 -> MILESTONE_1024
            2048 -> MILESTONE_2048
            else -> null
        }

        fun combo(merges: Int): GameSound? = when {
            merges < 2 -> null
            merges == 2 -> COMBO_2
            merges == 3 -> COMBO_3
            else -> COMBO_4
        }
    }
}

private fun tone(freq: Double, ms: Int, wave: Wave, gain: Double) = listOf(Note(freq, 0, ms, wave, gain))

private fun sequence(freqs: List<Double>, stepMs: Int, durationMs: Int, wave: Wave, gain: Double) =
    freqs.mapIndexed { i, f -> Note(f, i * stepMs, durationMs, wave, gain) }

data class Cue(val sound: GameSound, val delayMs: Long)

/** AU-01: which sounds a game event plays, with the web game's timing. */
object SoundCues {
    const val SPAWN_DELAY_MS = 20L
    const val COMBO_DELAY_MS = 150L
    const val MILESTONE_DELAY_MS = 200L
    const val WIN_DELAY_MS = 300L
    const val GAME_OVER_DELAY_MS = 200L

    fun forMove(outcome: MoveOutcome): List<Cue> {
        if (!outcome.moved) return listOf(Cue(GameSound.INVALID, 0))
        val cues = mutableListOf<Cue>()
        for (value in outcome.mergedValues) {
            cues += Cue(GameSound.merge(value), 0)
            GameSound.milestone(value)?.let { cues += Cue(it, MILESTONE_DELAY_MS) }
        }
        GameSound.combo(outcome.mergedValues.size)?.let { cues += Cue(it, COMBO_DELAY_MS) }
        if (outcome.mergedValues.isEmpty()) cues += Cue(GameSound.MOVE, 0)
        if (outcome.spawned != null) cues += Cue(GameSound.SPAWN, SPAWN_DELAY_MS)
        if (outcome.reachedWin) cues += Cue(GameSound.WIN, WIN_DELAY_MS)
        if (outcome.gameOver) cues += Cue(GameSound.GAME_OVER, GAME_OVER_DELAY_MS)
        return cues
    }

    fun forUndo(): List<Cue> = listOf(Cue(GameSound.UNDO, 0))

    fun forNewGame(): List<Cue> = listOf(Cue(GameSound.NEW_GAME, 0))
}
