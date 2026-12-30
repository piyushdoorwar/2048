package com.piyushdoorwar.twofold.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GameEngineTest {

    /** Moves a single row left on an otherwise empty board and returns the row before the spawn. */
    private fun slideLeft(vararg rowValues: Int): List<Int> {
        val values = IntArray(Board.CELLS)
        rowValues.forEachIndexed { i, v -> values[i] = v }
        val out = GameEngine.move(stateOf(boardOf(*values)), Direction.LEFT, FirstCellTwo)
        // FirstCellTwo spawns into the first empty cell; read the row from the pre-spawn board.
        val spawned = out.spawned
        val board = if (spawned != null) out.state.board.with(spawned.row, spawned.col, null) else out.state.board
        return row(board, 0)
    }

    @Test
    fun `GM-02 new game has score 0 and two tiles of 2 in different cells`() {
        repeat(50) { seed ->
            val state = GameEngine.newGame(Random(seed))
            assertEquals(0, state.score)
            assertFalse(state.won)
            assertFalse(state.canUndo)
            val tiles = state.board.tiles
            assertEquals(2, tiles.size)
            assertTrue(tiles.all { it.tile.value == 2 })
            assertNotEquals(tiles[0].row to tiles[0].col, tiles[1].row to tiles[1].col)
        }
    }

    @Test
    fun `GM-03 example rows merge each tile once with the pair nearest the wall first`() {
        assertEquals(listOf(4, 4, 0, 0), slideLeft(2, 2, 2, 2))
        assertEquals(listOf(4, 2, 0, 0), slideLeft(2, 2, 2, 0))
        assertEquals(listOf(8, 8, 0, 0), slideLeft(4, 4, 8, 0))
        assertEquals(listOf(4, 0, 0, 0), slideLeft(0, 2, 0, 2))
        assertEquals(listOf(2, 4, 2, 0), slideLeft(2, 4, 0, 2))
        assertEquals(listOf(4, 8, 0, 0), slideLeft(2, 2, 4, 4))
    }

    @Test
    fun `GM-03 every direction slides toward its wall`() {
        val board = boardOf(
            2, 0, 0, 2,
            0, 0, 0, 0,
            0, 0, 0, 0,
            2, 0, 0, 0,
        )
        val right = GameEngine.move(stateOf(board), Direction.RIGHT, FirstCellTwo)
        assertEquals(4, right.state.board[0, 3]?.value)
        assertEquals(2, right.state.board[3, 3]?.value)

        val down = GameEngine.move(stateOf(board), Direction.DOWN, FirstCellTwo)
        assertEquals(4, down.state.board[3, 0]?.value)
        assertEquals(2, down.state.board[3, 3]?.value)

        val up = GameEngine.move(stateOf(board), Direction.UP, FirstCellTwo)
        assertEquals(4, up.state.board[0, 0]?.value)
        assertEquals(2, up.state.board[0, 3]?.value)
    }

    @Test
    fun `GM-03 the surviving tile keeps the id of the tile nearer the wall and the other becomes a ghost`() {
        val board = boardOf(
            0, 2, 0, 2,
            0, 0, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
        )
        val out = GameEngine.move(stateOf(board), Direction.LEFT, FirstCellTwo)
        val survivor = out.state.board.tiles.first { it.tile.value == 4 }
        assertEquals(1, survivor.tile.id)
        assertEquals(setOf(1), out.mergedIds)
        assertEquals(listOf(PlacedTile(Tile(2, 2), 0, 0)), out.ghosts)
    }

    @Test
    fun `GM-04 a move that changes nothing spawns nothing and keeps state and undo`() {
        val previous = Snapshot(boardOf(2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), 0)
        val state = stateOf(boardOf(2, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), score = 12)
            .copy(undo = previous)
        val out = GameEngine.move(state, Direction.LEFT, FirstCellTwo)
        assertFalse(out.moved)
        assertSame(state, out.state)
        assertNull(out.spawned)
        assertEquals(previous, out.state.undo)
    }

    @Test
    fun `GM-05 one spawn per valid move into an empty cell`() {
        val board = boardOf(2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        repeat(200) { seed ->
            val out = GameEngine.move(stateOf(board), Direction.RIGHT, Random(seed))
            val spawned = out.spawned!!
            assertTrue(spawned.tile.value == 2 || spawned.tile.value == 4)
            assertEquals(2, out.state.board.tiles.size)
            assertFalse(spawned.row == 0 && spawned.col == 3)
        }
    }

    @Test
    fun `GM-05 a 4 spawns only below the 0_1 threshold`() {
        val state = stateOf(boardOf(2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))
        fun valueFor(roll: Double): Int {
            val random = object : Random() {
                override fun nextBits(bitCount: Int) = 0
                override fun nextInt(until: Int) = 0
                override fun nextDouble() = roll
            }
            return GameEngine.spawn(state, random).second!!.tile.value
        }
        assertEquals(4, valueFor(0.0))
        assertEquals(4, valueFor(0.0999))
        assertEquals(2, valueFor(0.1))
        assertEquals(2, valueFor(0.9999))
    }

    @Test
    fun `GM-05 spawn frequency is close to 90 percent twos`() {
        val random = Random(42)
        val state = stateOf(Board.EMPTY)
        val fours = (1..20_000).count { GameEngine.spawn(state, random).second!!.tile.value == 4 }
        assertTrue("fours=$fours", fours in 1_700..2_300)
    }

    @Test
    fun `GM-06 merges add the new tile values to the score`() {
        val board = boardOf(
            2, 2, 4, 4,
            8, 8, 0, 0,
            0, 0, 0, 0,
            0, 0, 0, 0,
        )
        val out = GameEngine.move(stateOf(board, score = 10), Direction.LEFT, FirstCellTwo)
        assertEquals(10 + 4 + 8 + 16, out.state.score)
        assertEquals(listOf(4, 8, 16), out.mergedValues)
    }

    @Test
    fun `GM-07 reachedWin is true only on the first move that makes 2048`() {
        val board = boardOf(1024, 1024, 0, 0, 1024, 1024, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        val first = GameEngine.move(stateOf(board), Direction.LEFT, FirstCellTwo)
        assertTrue(first.reachedWin)
        assertTrue(first.state.won)
        // Later moves in the same game never report the win again.
        val second = GameEngine.move(first.state, Direction.DOWN, FirstCellTwo)
        assertTrue(second.moved)
        assertFalse(second.reachedWin)
        assertTrue(second.state.won)
    }

    @Test
    fun `GM-08 game over only when full with no equal neighbours`() {
        val stuck = boardOf(
            2, 4, 2, 4,
            4, 2, 4, 2,
            2, 4, 2, 4,
            4, 2, 4, 2,
        )
        assertFalse(stuck.canMove())
        val mergeable = boardOf(
            2, 4, 2, 4,
            4, 2, 4, 2,
            2, 4, 2, 4,
            4, 2, 4, 4,
        )
        assertTrue(mergeable.canMove())
        val withHole = boardOf(
            2, 4, 2, 4,
            4, 2, 4, 2,
            2, 4, 2, 4,
            4, 2, 4, 0,
        )
        assertTrue(withHole.canMove())
    }

    @Test
    fun `GM-08 a move reports game over only when the board it leaves is stuck`() {
        // The spawn lands in (0,0) and completes a checkerboard.
        val stuckAfter = GameEngine.move(
            stateOf(boardOf(4, 2, 4, 0, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2)), Direction.RIGHT, FirstCellTwo,
        )
        assertTrue(stuckAfter.moved)
        assertEquals(listOf(2, 4, 2, 4), row(stuckAfter.state.board, 0))
        assertTrue(stuckAfter.gameOver)
        assertTrue(stuckAfter.state.isOver)

        // The spawned 2 sits next to a 2, so play goes on.
        val stillOpen = GameEngine.move(
            stateOf(boardOf(2, 4, 2, 0, 4, 2, 4, 2, 2, 4, 2, 4, 4, 2, 4, 2)), Direction.RIGHT, FirstCellTwo,
        )
        assertEquals(listOf(2, 2, 4, 2), row(stillOpen.state.board, 0))
        assertFalse(stillOpen.gameOver)
    }

    @Test
    fun `GM-09 undo restores the previous board and score once`() {
        val start = stateOf(boardOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), score = 8)
        val out = GameEngine.move(start, Direction.LEFT, FirstCellTwo)
        assertTrue(out.state.canUndo)
        val undone = GameEngine.undo(out.state)!!
        assertEquals(start.board, undone.board)
        assertEquals(8, undone.score)
        assertFalse(undone.canUndo)
        assertNull(GameEngine.undo(undone))
        assertFalse(GameEngine.newGame(Random(1)).canUndo)
    }

    @Test
    fun `GM-06 the best score never goes down`() {
        assertEquals(120, GameEngine.best(120, 40))
        assertEquals(160, GameEngine.best(120, 160))
        assertEquals(0, GameEngine.best(0, 0))
    }

    @Test
    fun `GM-10 a new game needs confirmation only when there is a score to lose`() {
        assertFalse(GameEngine.needsNewGameConfirmation(GameEngine.newGame(Random(3))))
        assertTrue(GameEngine.needsNewGameConfirmation(stateOf(boardOf(2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0), score = 4)))
        assertFalse(GameEngine.needsNewGameConfirmation(stateOf(boardOf(2, 2, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0))))
    }
}
