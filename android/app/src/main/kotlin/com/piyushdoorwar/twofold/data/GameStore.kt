package com.piyushdoorwar.twofold.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

// PS-04: a corrupt file is replaced with empty data instead of crashing.
private val Context.gameData: DataStore<Preferences> by preferencesDataStore(
    name = "twofold",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/** PS-01..PS-03: the current game, the best score and the volume, on this device only. */
class GameStore(context: Context) {
    private val store = context.applicationContext.gameData

    data class Saved(val game: String?, val best: Int, val volume: Int)

    suspend fun load(): Saved = try {
        val prefs = store.data.first()
        Saved(
            game = prefs[GAME],
            best = (prefs[BEST] ?: 0).coerceAtLeast(0),
            volume = normalizeVolume(prefs[VOLUME] ?: DEFAULT_VOLUME),
        )
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Saved(game = null, best = 0, volume = DEFAULT_VOLUME)
    }

    suspend fun saveGame(game: String, best: Int) {
        runCatchingIo { store.edit { it[GAME] = game; it[BEST] = best } }
    }

    suspend fun saveVolume(volume: Int) {
        runCatchingIo { store.edit { it[VOLUME] = normalizeVolume(volume) } }
    }

    private suspend fun runCatchingIo(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // A failed write loses at most this move; the game keeps going (PS-04).
        }
    }

    companion object {
        const val DEFAULT_VOLUME = 20
        private val GAME = stringPreferencesKey("game_state")
        private val BEST = intPreferencesKey("best")
        private val VOLUME = intPreferencesKey("volume")

        /** PS-03: 0 to 100 in steps of 5. */
        fun normalizeVolume(volume: Int): Int = ((volume.coerceIn(0, 100) + 2) / 5) * 5
    }
}
