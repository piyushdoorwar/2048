package com.piyushdoorwar.twofold.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.piyushdoorwar.twofold.sound.Cue
import com.piyushdoorwar.twofold.sound.GameSound
import com.piyushdoorwar.twofold.sound.ToneSynth
import com.piyushdoorwar.twofold.sound.Wav
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * AU-01..AU-04: renders each sound to a WAV file in the cache folder once, off the main
 * thread, and plays it through SoundPool with game audio attributes. It never asks for audio
 * focus, so other audio keeps playing.
 */
class SoundPlayer(context: Context, private val scope: CoroutineScope) {
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val soundIds = ConcurrentHashMap<GameSound, Int>()
    private val ready: MutableSet<Int> = ConcurrentHashMap.newKeySet()

    @Volatile
    private var on = true

    init {
        pool.setOnLoadCompleteListener { _, id, status -> if (status == 0) ready += id }
        val dir = File(context.applicationContext.cacheDir, "sounds")
        scope.launch(Dispatchers.Default) {
            dir.mkdirs()
            for (sound in GameSound.entries) {
                val file = File(dir, "${sound.name.lowercase()}-v$CACHE_VERSION.wav")
                if (!file.exists() || file.length() <= Wav.HEADER_BYTES) {
                    val tmp = File(dir, file.name + ".tmp")
                    tmp.writeBytes(Wav.encode(ToneSynth.render(sound.notes)))
                    tmp.renameTo(file)
                }
                soundIds[sound] = pool.load(file.path, 1)
            }
        }
    }

    /** AU-02 */
    fun setOn(sound: Boolean) {
        on = sound
    }

    fun play(cues: List<Cue>) {
        for (cue in cues) {
            if (cue.delayMs <= 0L) {
                playNow(cue.sound)
            } else {
                scope.launch {
                    delay(cue.delayMs)
                    playNow(cue.sound)
                }
            }
        }
    }

    private fun playNow(sound: GameSound) {
        if (!on) return
        val id = soundIds[sound] ?: return
        if (id in ready) pool.play(id, LOUDNESS, LOUDNESS, 1, 0, 1f)
    }

    fun release() {
        pool.release()
    }

    private companion object {
        const val MAX_STREAMS = 8
        const val LOUDNESS = 0.35f
        // Bump when ToneSynth or the sound table changes, so old cached files are not reused.
        const val CACHE_VERSION = 1
    }
}
