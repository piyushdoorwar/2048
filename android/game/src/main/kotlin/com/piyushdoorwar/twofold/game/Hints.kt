package com.piyushdoorwar.twofold.game

/** GM-11: which tiles can merge with a neighbour, and toward which neighbour. */
object Hints {
    const val IDLE_MILLIS = 4_000L

    // Same order as the web game: left, right, up, down.
    private val ORDER = listOf(Direction.LEFT, Direction.RIGHT, Direction.UP, Direction.DOWN)

    fun of(board: Board): Map<Int, Direction> {
        val hints = LinkedHashMap<Int, Direction>()
        for (placed in board.tiles) {
            for (dir in ORDER) {
                val r = placed.row + dir.dRow
                val c = placed.col + dir.dCol
                if (r !in 0 until Board.SIZE || c !in 0 until Board.SIZE) continue
                if (board[r, c]?.value == placed.tile.value) {
                    hints[placed.tile.id] = dir
                    break
                }
            }
        }
        return hints
    }
}
