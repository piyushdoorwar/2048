package com.piyushdoorwar.twofold.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RulesSupportTest {

    @Test
    fun `GM-11 hints point each mergeable tile at its first equal neighbour`() {
        val board = boardOf(
            2, 2, 4, 0,
            0, 0, 4, 0,
            8, 0, 0, 0,
            0, 0, 0, 16,
        )
        // ids: 2->1, 2->2, 4->3, 4->4, 8->5, 16->6
        assertEquals(
            mapOf(1 to Direction.RIGHT, 2 to Direction.LEFT, 3 to Direction.DOWN, 4 to Direction.UP),
            Hints.of(board),
        )
    }

    @Test
    fun `GM-11 a board with no pairs has no hints`() {
        assertTrue(Hints.of(boardOf(2, 4, 0, 0, 4, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)).isEmpty())
    }

    @Test
    fun `IN-01 swipes below the threshold are ignored and the dominant axis wins`() {
        assertNull(Swipe.classify(10f, -20f, 24f))
        assertEquals(Direction.RIGHT, Swipe.classify(30f, 10f, 24f))
        assertEquals(Direction.LEFT, Swipe.classify(-30f, 29f, 24f))
        assertEquals(Direction.DOWN, Swipe.classify(5f, 40f, 24f))
        assertEquals(Direction.UP, Swipe.classify(-25f, -25f, 24f))
    }

    @Test
    fun `PS-01 the codec round-trips a game`() {
        val state = stateOf(boardOf(2, 0, 4, 8, 0, 16, 0, 0, 2048, 0, 0, 4096, 0, 0, 0, 2), score = 23456, won = true)
        val decoded = StateCodec.decode(StateCodec.encode(state))!!
        assertEquals(state.board.values(), decoded.board.values())
        assertEquals(23456, decoded.score)
        assertTrue(decoded.won)
        assertFalse(decoded.canUndo)
        assertEquals(decoded.board.tiles.size + 1, decoded.nextId)
    }

    @Test
    fun `PS-04 unreadable saved data returns null and never throws`() {
        val bad = listOf(
            null, "", "   ", "garbage", "v2|0|0|2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2",
            "v1|-1|0|2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2", "v1|0|2|2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2",
            "v1|0|0|2,0,0", "v1|0|0|3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2",
            "v1|0|0|1,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2", "v1|0|0|0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0",
            "v1|x|0|2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2", "v1|0|0|2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,a",
            "v1|0|0|2,0,0,0,0,0,0,0,0,0,0,0,0,0,0,2|extra",
        )
        bad.forEach { assertNull("accepted: $it", StateCodec.decode(it)) }
    }

    @Test
    fun `A11Y-01 the board description reads the score and rows`() {
        val text = BoardDescription.describe(boardOf(2, 0, 0, 4, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 8), 12)
        assertEquals(
            "Score 12. Row 1: 2, empty, empty, 4. Row 2: empty, empty, empty, empty. " +
                "Row 3: empty, empty, empty, empty. Row 4: empty, empty, empty, 8.",
            text,
        )
    }
}
