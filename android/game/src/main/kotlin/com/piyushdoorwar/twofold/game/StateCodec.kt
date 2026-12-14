package com.piyushdoorwar.twofold.game

/**
 * PS-01 / PS-04: the saved game as text: `v1|score|won|16 comma-separated values`.
 * Tile ids are reassigned on load and undo is not kept (GM-09).
 */
object StateCodec {
    private const val VERSION = "v1"

    fun encode(state: GameState): String =
        listOf(VERSION, state.score.toString(), if (state.won) "1" else "0", state.board.values().joinToString(","))
            .joinToString("|")

    /** Returns null for anything that is not a valid saved game; never throws. */
    fun decode(text: String?): GameState? {
        if (text.isNullOrBlank()) return null
        val parts = text.trim().split("|")
        if (parts.size != 4 || parts[0] != VERSION) return null
        val score = parts[1].toIntOrNull()?.takeIf { it >= 0 } ?: return null
        val won = when (parts[2]) {
            "0" -> false
            "1" -> true
            else -> return null
        }
        val values = parts[3].split(",").map { it.toIntOrNull() ?: return null }
        if (values.size != Board.CELLS) return null
        if (values.any { it != 0 && !isTileValue(it) }) return null
        if (values.none { it != 0 }) return null
        var nextId = 1
        val cells = values.map { v -> if (v == 0) null else Tile(nextId++, v) }
        return GameState(Board.of(cells), score, won, nextId, undo = null)
    }

    private fun isTileValue(v: Int): Boolean = v >= 2 && v <= (1 shl 30) && (v and (v - 1)) == 0
}
