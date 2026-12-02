package com.aren.thewitnesspuzzle

import com.aren.thewitnesspuzzle.puzzle.factory.Difficulty
import org.junit.Assert.*
import org.junit.Test

class PuzzleFactoryTest {

    @Test
    fun testDifficultyEnumValues() {
        assertEquals("Very Easy", Difficulty.VERY_EASY.toUserFriendlyString())
        assertEquals("Easy", Difficulty.EASY.toUserFriendlyString())
        assertEquals("Normal", Difficulty.NORMAL.toUserFriendlyString())
        assertEquals("Hard", Difficulty.HARD.toUserFriendlyString())
        assertEquals("Very Hard", Difficulty.VERY_HARD.toUserFriendlyString())
        assertEquals("Custom Pattern", Difficulty.CUSTOM_PATTERN.toUserFriendlyString())
        assertEquals("Always Solvable", Difficulty.ALWAYS_SOLVABLE.toUserFriendlyString())
    }

    @Test
    fun testDifficultyFromString() {
        assertEquals(Difficulty.EASY, Difficulty.fromString("easy"))
        assertEquals(Difficulty.HARD, Difficulty.fromString("HARD"))
        assertEquals(Difficulty.VERY_HARD, Difficulty.fromString("Very_Hard"))
        assertNull(Difficulty.fromString("invalid_difficulty"))
    }
}
