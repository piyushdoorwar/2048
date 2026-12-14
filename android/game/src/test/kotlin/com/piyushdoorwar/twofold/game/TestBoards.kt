package com.piyushdoorwar.twofold.game

import kotlin.random.Random

/** Builds a board from values in row-major order; ids are 1, 2, 3... for non-empty cells. */
fun boardOf(vararg values: Int): Board {
    require(values.size == Board.CELLS)
    var id = 1
    return Board.of(values.map { if (it == 0) null else Tile(id++, it) })
}

fun stateOf(board: Board, score: Int = 0, won: Boolean = false): GameState =
    GameState(board, score, won, nextId = 100)

/** A random source that always picks the first empty cell and a 2. */
object FirstCellTwo : Random() {
    override fun nextBits(bitCount: Int): Int = 0
    override fun nextInt(until: Int): Int = 0
    override fun nextDouble(): Double = 0.5
}

fun row(board: Board, r: Int): List<Int> = (0 until Board.SIZE).map { board[r, it]?.value ?: 0 }
