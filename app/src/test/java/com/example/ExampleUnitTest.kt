package com.example

import com.example.engine.LevelGenerator
import com.example.model.BlockType
import com.example.model.Direction
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testAllStaticClassicLevelsSolvable() {
        assertEquals(10, LevelGenerator.STATIC_CLASSIC_LEVELS.size)
        for (lvlNum in 1..10) {
            val level = LevelGenerator.generateLevel(lvlNum)
            assertEquals(lvlNum, level.level)
            assertFalse("Level $lvlNum has overlapping blocks", LevelGenerator.hasBoardOverlap(level.blocks, 6))
            val target = level.blocks.firstOrNull { it.type == BlockType.TARGET }
            assertNotNull("Level $lvlNum missing target block", target)
            assertEquals(Direction.H, target?.dir)

            val minMoves = LevelGenerator.solve(level.blocks)
            assertTrue("Level $lvlNum should be solvable (got $minMoves)", minMoves > 0)

            val hint = LevelGenerator.getBestNextMove(level.blocks)
            assertNotNull("Level $lvlNum should return a valid BFS hint", hint)
        }
    }

    @Test
    fun testProceduralClassicLevelsSolvable() {
        for (lvlNum in 11..15) {
            val level = LevelGenerator.generateLevel(lvlNum)
            assertEquals(lvlNum, level.level)
            assertFalse(LevelGenerator.hasBoardOverlap(level.blocks, 6))
            assertTrue(LevelGenerator.solve(level.blocks) > 0)
        }
    }

    @Test
    fun testScrewLevelGeneration() {
        for (lvlNum in 1..5) {
            val level = LevelGenerator.generateScrewLevel(lvlNum)
            assertEquals(lvlNum, level.level)
            assertTrue(level.blocks.isNotEmpty())
            assertTrue(level.gates.isNotEmpty())
        }
    }
}
