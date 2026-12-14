package com.piyushdoorwar.twofold.sound

import com.piyushdoorwar.twofold.game.Board
import com.piyushdoorwar.twofold.game.GameState
import com.piyushdoorwar.twofold.game.MoveOutcome
import com.piyushdoorwar.twofold.game.PlacedTile
import com.piyushdoorwar.twofold.game.Tile
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

class SoundTest {
    private val state = GameState(Board.EMPTY, 0, false, 1)
    private val spawn = PlacedTile(Tile(9, 2), 0, 0)

    @Test
    fun `AU-01 every sound renders to audible in-range PCM of the expected length`() {
        for (sound in GameSound.entries) {
            val pcm = ToneSynth.render(sound.notes)
            val endMs = sound.notes.maxOf { it.startMs + it.durationMs } + 10
            assertEquals(sound.name, endMs * ToneSynth.SAMPLE_RATE / 1000.0, pcm.size.toDouble(), 2.0)
            val peak = pcm.maxOf { abs(it.toInt()) }
            assertTrue("${sound.name} peak $peak", peak in 1_000..Short.MAX_VALUE.toInt())
        }
    }

    @Test
    fun `AU-01 the envelope starts and ends near silence`() {
        assertTrue(ToneSynth.envelope(0.0, 0.1, 0.5) < 0.001)
        assertEquals(0.5, ToneSynth.envelope(0.01, 0.1, 0.5), 0.01)
        assertTrue(ToneSynth.envelope(0.0999, 0.1, 0.5) < 0.001)
        assertEquals(0.0, ToneSynth.envelope(0.2, 0.1, 0.5), 0.0)
    }

    @Test
    fun `AU-01 the WAV header describes 16-bit mono PCM`() {
        val samples = shortArrayOf(1, -1, 300, -300)
        val wav = Wav.encode(samples, 44_100)
        assertEquals(Wav.HEADER_BYTES + 8, wav.size)
        assertArrayEquals("RIFF".toByteArray(), wav.copyOfRange(0, 4))
        assertArrayEquals("WAVE".toByteArray(), wav.copyOfRange(8, 12))
        val b = ByteBuffer.wrap(wav).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(36 + 8, b.getInt(4))
        assertEquals(1, b.getShort(20).toInt())
        assertEquals(1, b.getShort(22).toInt())
        assertEquals(44_100, b.getInt(24))
        assertEquals(16, b.getShort(34).toInt())
        assertEquals(8, b.getInt(40))
        assertEquals(300, b.getShort(48).toInt())
    }

    @Test
    fun `AU-01 an invalid move plays only the invalid tone`() {
        assertEquals(listOf(Cue(GameSound.INVALID, 0)), SoundCues.forMove(MoveOutcome(state, moved = false)))
    }

    @Test
    fun `AU-01 a slide without merges plays move then spawn`() {
        val cues = SoundCues.forMove(MoveOutcome(state, moved = true, spawned = spawn))
        assertEquals(listOf(Cue(GameSound.MOVE, 0), Cue(GameSound.SPAWN, SoundCues.SPAWN_DELAY_MS)), cues)
    }

    @Test
    fun `AU-01 merges play their tones, a combo, milestones and the win with web timing`() {
        val cues = SoundCues.forMove(
            MoveOutcome(state, moved = true, mergedValues = listOf(2048, 4, 8192), spawned = spawn, reachedWin = true),
        )
        assertEquals(
            listOf(
                Cue(GameSound.MERGE_2048, 0),
                Cue(GameSound.MILESTONE_2048, 200),
                Cue(GameSound.MERGE_4, 0),
                Cue(GameSound.MERGE_2, 0),
                Cue(GameSound.COMBO_3, 150),
                Cue(GameSound.SPAWN, 20),
                Cue(GameSound.WIN, 300),
            ),
            cues,
        )
    }

    @Test
    fun `AU-01 game over plays the descending tones`() {
        val cues = SoundCues.forMove(MoveOutcome(state, moved = true, mergedValues = listOf(4), gameOver = true))
        assertEquals(Cue(GameSound.GAME_OVER, 200), cues.last())
        assertEquals(GameSound.COMBO_4, GameSound.combo(7))
    }
}
