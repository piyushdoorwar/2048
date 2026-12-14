package com.piyushdoorwar.twofold.game

import kotlin.random.Random

/** The board and score before the last valid move (GM-09). */
data class Snapshot(val board: Board, val score: Int)

data class GameState(
    val board: Board,
    val score: Int,
    /** True once a 2048 tile has appeared in this game (GM-07). */
    val won: Boolean,
    val nextId: Int,
    val undo: Snapshot? = null,
) {
    val canUndo: Boolean get() = undo != null
    val isOver: Boolean get() = !board.canMove()
}

data class MoveOutcome(
    val state: GameState,
    val moved: Boolean,
    /** The value of each tile a merge produced, in board order (GM-06, AU-01). */
    val mergedValues: List<Int> = emptyList(),
    /** Ids of tiles that a merge produced, for the merge pop (UI-03). */
    val mergedIds: Set<Int> = emptySet(),
    /** Tiles consumed by a merge, at the cell they slid into before disappearing (UI-03). */
    val ghosts: List<PlacedTile> = emptyList(),
    val spawned: PlacedTile? = null,
    /** True only on the move that first makes a 2048 tile in this game (GM-07). */
    val reachedWin: Boolean = false,
    val gameOver: Boolean = false,
)

object GameEngine {
    const val WIN_VALUE = 2048
    const val FOUR_PROBABILITY = 0.1

    /** GM-02: score 0 and two tiles of 2 in different random cells. */
    fun newGame(random: Random): GameState {
        var state = GameState(Board.EMPTY, score = 0, won = false, nextId = 1)
        repeat(2) { state = spawn(state, random, onlyTwos = true).first }
        return state
    }

    /** GM-05: one tile in a uniformly random empty cell, 4 with probability 0.1, else 2. */
    fun spawn(state: GameState, random: Random, onlyTwos: Boolean = false): Pair<GameState, PlacedTile?> {
        val empty = state.board.emptyCells()
        if (empty.isEmpty()) return state to null
        val cell = empty[random.nextInt(empty.size)]
        val value = if (onlyTwos || random.nextDouble() >= FOUR_PROBABILITY) 2 else 4
        val tile = Tile(state.nextId, value)
        val next = state.copy(board = state.board.with(cell.row, cell.col, tile), nextId = state.nextId + 1)
        return next to PlacedTile(tile, cell.row, cell.col)
    }

    /** GM-03..GM-09: slide and merge, then spawn when something moved. */
    fun move(state: GameState, direction: Direction, random: Random): MoveOutcome {
        var board = Board.EMPTY
        var gained = 0
        val mergedValues = mutableListOf<Int>()
        val mergedIds = mutableSetOf<Int>()
        val ghosts = mutableListOf<PlacedTile>()

        for (line in 0 until Board.SIZE) {
            val cells = lineCells(direction, line)
            val placed = mutableListOf<Tile>()
            var lastMerged = false
            for (cell in cells) {
                val tile = state.board[cell.row, cell.col] ?: continue
                val last = placed.lastOrNull()
                if (last != null && !lastMerged && last.value == tile.value) {
                    // GM-03: the tile nearer the wall survives; the other slides into it.
                    val merged = Tile(last.id, last.value * 2)
                    placed[placed.lastIndex] = merged
                    lastMerged = true
                    gained += merged.value
                    mergedValues += merged.value
                    mergedIds += merged.id
                    val dest = cells[placed.lastIndex]
                    ghosts += PlacedTile(tile, dest.row, dest.col)
                } else {
                    placed += tile
                    lastMerged = false
                }
            }
            placed.forEachIndexed { i, t -> board = board.with(cells[i].row, cells[i].col, t) }
        }

        // GM-04: nothing changed, so this is not a move.
        if (board == state.board) return MoveOutcome(state, moved = false)

        val moved = state.copy(
            board = board,
            score = state.score + gained,
            undo = Snapshot(state.board, state.score),
        )
        val reachedWin = !state.won && board.maxValue() >= WIN_VALUE
        val (spawnedState, spawned) = spawn(moved.copy(won = state.won || reachedWin), random)
        return MoveOutcome(
            state = spawnedState,
            moved = true,
            mergedValues = mergedValues,
            mergedIds = mergedIds,
            ghosts = ghosts,
            spawned = spawned,
            reachedWin = reachedWin,
            gameOver = spawnedState.isOver,
        )
    }

    /** GM-06: the best score never goes down, including after undo or a new game. */
    fun best(previousBest: Int, score: Int): Int = maxOf(previousBest, score)

    /** GM-10: ask before replacing a game that has any progress. */
    fun needsNewGameConfirmation(state: GameState): Boolean =
        state.score > 0 || state.board.tiles.size > 2

    /** GM-09: one level of undo; null when there is nothing to undo. */
    fun undo(state: GameState): GameState? =
        state.undo?.let { GameState(it.board, it.score, state.won, state.nextId, undo = null) }

    /** The cells of one row or column, starting at the wall the move points at. */
    internal fun lineCells(direction: Direction, line: Int): List<Cell> {
        val n = Board.SIZE
        return when (direction) {
            Direction.LEFT -> (0 until n).map { Cell(line, it) }
            Direction.RIGHT -> (n - 1 downTo 0).map { Cell(line, it) }
            Direction.UP -> (0 until n).map { Cell(it, line) }
            Direction.DOWN -> (n - 1 downTo 0).map { Cell(it, line) }
        }
    }
}
