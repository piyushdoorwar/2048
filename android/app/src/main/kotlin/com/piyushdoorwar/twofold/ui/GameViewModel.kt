package com.piyushdoorwar.twofold.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.piyushdoorwar.twofold.audio.SoundPlayer
import com.piyushdoorwar.twofold.data.GameStore
import com.piyushdoorwar.twofold.game.Board
import com.piyushdoorwar.twofold.game.Direction
import com.piyushdoorwar.twofold.game.GameEngine
import com.piyushdoorwar.twofold.game.GameState
import com.piyushdoorwar.twofold.game.Hints
import com.piyushdoorwar.twofold.game.MoveOutcome
import com.piyushdoorwar.twofold.game.StateCodec
import com.piyushdoorwar.twofold.sound.Cue
import com.piyushdoorwar.twofold.sound.GameSound
import com.piyushdoorwar.twofold.sound.SoundCues
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/** One tile as drawn, including tiles that a merge consumed (ghosts, UI-03). */
data class TileUi(
    val id: Int,
    val value: Int,
    val row: Int,
    val col: Int,
    val isNew: Boolean = false,
    /** Changes each time this tile is produced by a merge, to replay the pop. 0 means none. */
    val popGeneration: Int = 0,
    val ghost: Boolean = false,
)

enum class GameDialog { WIN, GAME_OVER, CONFIRM_NEW_GAME, HOW_TO_PLAY }

enum class Haptic { MOVE, REJECT }

/** GM-04: the last move that could not be made. `count` tells two in the same direction apart. */
data class Refused(val direction: Direction, val count: Int)

data class GameUiState(
    val loaded: Boolean = false,
    val board: Board = Board.EMPTY,
    val tiles: List<TileUi> = emptyList(),
    val score: Int = 0,
    val best: Int = 0,
    val canUndo: Boolean = false,
    val dialog: GameDialog? = null,
    val hints: Map<Int, Direction> = emptyMap(),
    val refused: Refused? = null,
    /** UI-11: true from the start of the app until the opening has played or been skipped. */
    val opening: Boolean = true,
    val sound: Boolean = true,
    /** Points from the last move, to show rising from the score. `moves` tells two equal gains apart. */
    val gained: Int = 0,
    val moves: Int = 0,
)

class GameViewModel(
    private val store: GameStore,
    soundPlayer: (CoroutineScope) -> SoundPlayer,
    private val random: Random = Random.Default,
) : ViewModel() {

    private val sounds = soundPlayer(viewModelScope)
    private val _ui = MutableStateFlow(GameUiState())
    val ui: StateFlow<GameUiState> = _ui.asStateFlow()

    private val _haptics = MutableSharedFlow<Haptic>(extraBufferCapacity = 8)
    val haptics: SharedFlow<Haptic> = _haptics.asSharedFlow()

    private var game: GameState? = null
    private var generation = 0
    private var hintJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = store.load()
            // PS-04: unreadable or missing saved data starts a new game.
            val restored = StateCodec.decode(saved.game)
            val state = restored ?: GameEngine.newGame(random)
            game = state
            sounds.setOn(saved.sound)
            _ui.value = GameUiState(sound = saved.sound, best = GameEngine.best(saved.best, state.score))
                .withGame(state, outcome = null, newIds = if (restored == null) state.board.tiles.map { it.tile.id }.toSet() else emptySet())
                .copy(loaded = true)
            if (restored == null) persist(state)
            restartHints()
        }
    }

    fun move(direction: Direction) {
        val state = game ?: return
        if (_ui.value.dialog != null || _ui.value.opening) return
        val outcome = GameEngine.move(state, direction, random)
        sounds.play(SoundCues.forMove(outcome))
        restartHints()
        if (!outcome.moved) {
            // GM-04: not a move; the player gets the invalid-move feedback.
            _haptics.tryEmit(Haptic.REJECT)
            _ui.update { it.copy(refused = Refused(direction, (it.refused?.count ?: 0) + 1)) }
            return
        }
        _haptics.tryEmit(Haptic.MOVE)
        game = outcome.state
        generation++
        val dialog = when {
            outcome.reachedWin -> GameDialog.WIN
            outcome.gameOver -> GameDialog.GAME_OVER
            else -> null
        }
        _ui.update {
            it.withGame(outcome.state, outcome, newIds = setOfNotNull(outcome.spawned?.tile?.id))
                .copy(dialog = dialog)
        }
        persist(outcome.state)
    }

    /** UI-11: the opening is heard as well as seen. */
    fun openingMerge(value: Int) =
        sounds.play(listOf(Cue(if (value == GameEngine.WIN_VALUE) GameSound.MILESTONE_2048 else GameSound.merge(value), 0)))

    fun endOpening() {
        if (!_ui.value.opening) return
        _ui.update { it.copy(opening = false) }
        restartHints()
    }

    fun undo() {
        val state = game ?: return
        val previous = GameEngine.undo(state) ?: return
        game = previous
        sounds.play(SoundCues.forUndo())
        _haptics.tryEmit(Haptic.MOVE)
        _ui.update { it.withGame(previous, outcome = null, newIds = emptySet()).copy(dialog = null) }
        persist(previous)
        restartHints()
    }

    /** GM-10: ask first when the current game has progress. */
    fun requestNewGame() {
        val state = game ?: return
        if (GameEngine.needsNewGameConfirmation(state)) {
            _ui.update { it.copy(dialog = GameDialog.CONFIRM_NEW_GAME) }
        } else {
            startNewGame()
        }
    }

    fun startNewGame() {
        if (game == null) return
        val state = GameEngine.newGame(random)
        game = state
        sounds.play(SoundCues.forNewGame())
        _ui.update {
            it.withGame(state, outcome = null, newIds = state.board.tiles.map { t -> t.tile.id }.toSet())
                .copy(dialog = null)
        }
        persist(state)
        restartHints()
    }

    /** GM-07: the win dialog shows once; playing on can still end the game. */
    fun keepGoing() {
        val over = game?.isOver == true
        _ui.update { it.copy(dialog = if (over) GameDialog.GAME_OVER else null) }
        restartHints()
    }

    fun showHowToPlay() {
        _ui.update { it.copy(dialog = GameDialog.HOW_TO_PLAY) }
        cancelHints()
    }

    fun closeDialog() {
        _ui.update { it.copy(dialog = null) }
        restartHints()
    }

    /** AU-02 / PS-03. Turning it on is heard at once. */
    fun toggleSound() {
        val on = !_ui.value.sound
        sounds.setOn(on)
        if (on) sounds.play(listOf(Cue(GameSound.MERGE_8, 0)))
        _ui.update { it.copy(sound = on) }
        viewModelScope.launch { store.saveSound(on) }
    }

    private fun GameUiState.withGame(state: GameState, outcome: MoveOutcome?, newIds: Set<Int>): GameUiState {
        val merged = outcome?.mergedIds ?: emptySet()
        val ghosts = outcome?.ghosts.orEmpty().map {
            TileUi(it.tile.id, it.tile.value, it.row, it.col, ghost = true)
        }
        val tiles = state.board.tiles.map {
            TileUi(
                id = it.tile.id,
                value = it.tile.value,
                row = it.row,
                col = it.col,
                isNew = it.tile.id in newIds,
                popGeneration = if (it.tile.id in merged) generation else 0,
            )
        }
        return copy(
            board = state.board,
            tiles = ghosts + tiles,
            score = state.score,
            best = GameEngine.best(best, state.score),
            canUndo = state.canUndo,
            hints = emptyMap(),
            gained = outcome?.mergedValues?.sum() ?: 0,
            moves = moves + 1,
        )
    }

    private fun persist(state: GameState) {
        val text = StateCodec.encode(state)
        val best = _ui.value.best
        viewModelScope.launch { store.saveGame(text, best) }
    }

    /** GM-11: hints appear after a quiet spell and any input hides them. */
    private fun restartHints() {
        cancelHints()
        hintJob = viewModelScope.launch {
            delay(Hints.IDLE_MILLIS)
            val state = game ?: return@launch
            if (_ui.value.dialog == null && !_ui.value.opening) _ui.update { it.copy(hints = Hints.of(state.board)) }
        }
    }

    private fun cancelHints() {
        hintJob?.cancel()
        if (_ui.value.hints.isNotEmpty()) _ui.update { it.copy(hints = emptyMap()) }
    }

    override fun onCleared() {
        sounds.release()
    }

    companion object {
        fun factory(context: Context) = viewModelFactory {
            initializer {
                val app = context.applicationContext
                GameViewModel(GameStore(app), soundPlayer = { scope -> SoundPlayer(app, scope) })
            }
        }
    }
}
