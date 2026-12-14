package com.piyushdoorwar.twofold.game

/** A move direction. Row 0 is the top, column 0 the left. */
enum class Direction(val dRow: Int, val dCol: Int) {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1),
}

/** A tile keeps its [id] while it slides, so the UI can animate it (UI-03, IN-04). */
data class Tile(val id: Int, val value: Int)

data class Cell(val row: Int, val col: Int)

data class PlacedTile(val tile: Tile, val row: Int, val col: Int)

/** GM-01: an immutable 4 by 4 board in row-major order. */
class Board private constructor(private val cells: List<Tile?>) {

    operator fun get(row: Int, col: Int): Tile? = cells[row * SIZE + col]

    fun with(row: Int, col: Int, tile: Tile?): Board =
        Board(cells.toMutableList().also { it[row * SIZE + col] = tile })

    val tiles: List<PlacedTile>
        get() = cells.mapIndexedNotNull { i, t -> t?.let { PlacedTile(it, i / SIZE, i % SIZE) } }

    fun emptyCells(): List<Cell> =
        cells.indices.filter { cells[it] == null }.map { Cell(it / SIZE, it % SIZE) }

    /** Values in row-major order, 0 for an empty cell. */
    fun values(): List<Int> = cells.map { it?.value ?: 0 }

    fun maxValue(): Int = cells.maxOf { it?.value ?: 0 }

    /** GM-08: false when every cell is full and no two neighbours are equal. */
    fun canMove(): Boolean {
        for (r in 0 until SIZE) for (c in 0 until SIZE) {
            val t = this[r, c] ?: return true
            if (r < SIZE - 1 && this[r + 1, c]?.value == t.value) return true
            if (c < SIZE - 1 && this[r, c + 1]?.value == t.value) return true
        }
        return false
    }

    override fun equals(other: Any?): Boolean = other is Board && other.cells == cells

    override fun hashCode(): Int = cells.hashCode()

    override fun toString(): String =
        (0 until SIZE).joinToString("/") { r -> (0 until SIZE).joinToString(" ") { c -> (this[r, c]?.value ?: 0).toString() } }

    companion object {
        const val SIZE = 4
        const val CELLS = SIZE * SIZE

        val EMPTY = Board(List(CELLS) { null })

        fun of(cells: List<Tile?>): Board {
            require(cells.size == CELLS) { "A board has $CELLS cells" }
            return Board(cells.toList())
        }
    }
}
