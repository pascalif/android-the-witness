package com.aren.thewitnesspuzzle.core

import com.aren.thewitnesspuzzle.core.color.PalettePreset
import com.aren.thewitnesspuzzle.core.cursor.Cursor
import com.aren.thewitnesspuzzle.core.puzzle.GridPuzzle
import com.aren.thewitnesspuzzle.core.rules.EndingPointRule
import com.aren.thewitnesspuzzle.core.rules.StartingPointRule
import org.junit.Assert.*
import org.junit.Test

class PuzzleCoreTest {

    @Test
    fun testGridPuzzleCreation() {
        val width = 4
        val height = 4
        val palette = PalettePreset.get("Entry_1")
        assertNotNull(palette)
        val puzzle = GridPuzzle(palette, width, height)

        assertEquals(width, puzzle.width)
        assertEquals(height, puzzle.height)

        // NxM grid has (N+1)*(M+1) vertices
        assertEquals((width + 1) * (height + 1), puzzle.vertices.size)
        // And N*M tiles
        assertEquals(width * height, puzzle.tiles.size)
    }

    @Test
    fun testStartingAndEndingPoints() {
        val palette = PalettePreset.get("Entry_1")
        val puzzle = GridPuzzle(palette, 3, 3)

        puzzle.addStartingPoint(0, 0)
        val startVertex = puzzle.getVertexAt(0, 0)
        assertNotNull(startVertex)
        assertTrue(startVertex.rule is StartingPointRule)

        val endEdge = puzzle.addEndingPoint(3, 3)
        assertNotNull(endEdge)
        assertTrue(puzzle.isEndingPoint(3, 3))
    }

    @Test
    fun testCursorNavigation() {
        val palette = PalettePreset.get("Entry_1")
        val puzzle = GridPuzzle(palette, 2, 2)
        puzzle.addStartingPoint(0, 0)
        val startVertex = puzzle.getVertexAt(0, 0)

        val cursor = Cursor(puzzle, startVertex)
        assertTrue(cursor.containsVertex(startVertex))
        assertEquals(startVertex, cursor.firstVisitedVertex)
        assertEquals(startVertex, cursor.lastVisitedVertex)
    }
}
