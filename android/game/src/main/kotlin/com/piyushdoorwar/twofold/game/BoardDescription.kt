package com.piyushdoorwar.twofold.game

/** A11Y-01: a spoken summary of the board. Labels come from app resources. */
object BoardDescription {
    data class Labels(
        val score: (Int) -> String = { "Score $it" },
        val row: (Int) -> String = { "Row $it" },
        val empty: String = "empty",
    )

    fun describe(board: Board, score: Int, labels: Labels = Labels()): String {
        val rows = (0 until Board.SIZE).joinToString(". ") { r ->
            val cells = (0 until Board.SIZE).joinToString(", ") { c -> board[r, c]?.value?.toString() ?: labels.empty }
            "${labels.row(r + 1)}: $cells"
        }
        return "${labels.score(score)}. $rows."
    }
}
