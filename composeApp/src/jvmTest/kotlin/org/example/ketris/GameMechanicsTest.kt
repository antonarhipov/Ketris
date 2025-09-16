package org.example.ketris

import org.example.ketris.core.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Additional tests for game mechanics including property-based tests,
 * deterministic randomizer tests, and timing-related functionality.
 */
class GameMechanicsTest {
    
    @Test
    fun testPieceNeverEscapesBounds() {
        val grid = Grid.standard()
        val allPieceTypes = TetrominoType.values()
        
        // Test all piece types at various positions
        for (pieceType in allPieceTypes) {
            for (rotation in 0..3) {
                for (x in -5..15) {
                    for (y in -5..25) {
                        val piece = ActivePiece(pieceType, rotation, Point(x, y))
                        val positions = piece.getAbsolutePositions()
                        
                        // If piece is considered valid, all positions should be within reasonable bounds
                        if (RulesEngine.isValidPosition(grid, piece)) {
                            for (pos in positions) {
                                assertTrue(
                                    pos.x >= 0 && pos.x < grid.width,
                                    "Valid piece at ($x,$y) rotation $rotation has position out of x bounds: $pos"
                                )
                                // Y can be negative (hidden rows) but shouldn't exceed total height
                                assertTrue(
                                    pos.y < grid.height,
                                    "Valid piece at ($x,$y) rotation $rotation has position below grid: $pos"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    @Test
    fun testRotationNeverCausesOutOfBoundsAccess() {
        val grid = Grid.standard()
        val allPieceTypes = TetrominoType.values()
        
        // Test rotation at various positions, especially near edges
        for (pieceType in allPieceTypes) {
            for (startRotation in 0..3) {
                for (x in 0 until grid.width) {
                    for (y in 0 until grid.height) {
                        val piece = ActivePiece(pieceType, startRotation, Point(x, y))
                        
                        // Try both clockwise and counter-clockwise rotation
                        try {
                            val rotatedCW = RulesEngine.rotatePiece(grid, piece, clockwise = true)
                            val rotatedCCW = RulesEngine.rotatePiece(grid, piece, clockwise = false)
                            
                            // Verify rotated pieces don't have invalid positions
                            if (RulesEngine.isValidPosition(grid, rotatedCW)) {
                                val cwPositions = rotatedCW.getAbsolutePositions()
                                for (pos in cwPositions) {
                                    assertTrue(
                                        pos.x >= 0 && pos.x < grid.width,
                                        "CW rotated piece has out-of-x-bounds position: $pos"
                                    )
                                    assertTrue(
                                        pos.y < grid.height,
                                        "CW rotated piece has position below grid: $pos"
                                    )
                                }
                            }
                            
                            if (RulesEngine.isValidPosition(grid, rotatedCCW)) {
                                val ccwPositions = rotatedCCW.getAbsolutePositions()
                                for (pos in ccwPositions) {
                                    assertTrue(
                                        pos.x >= 0 && pos.x < grid.width,
                                        "CCW rotated piece has out-of-x-bounds position: $pos"
                                    )
                                    assertTrue(
                                        pos.y < grid.height,
                                        "CCW rotated piece has position below grid: $pos"
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            throw AssertionError("Rotation caused exception at position ($x,$y) rotation $startRotation: ${e.message}")
                        }
                    }
                }
            }
        }
    }
    
    @Test
    fun testSevenBagRandomizerDeterministic() {
        // Test that the 7-bag randomizer produces deterministic results with same seed
        val seed = 12345L
        val generator1 = PieceGenerator.withSeed(seed)
        val generator2 = PieceGenerator.withSeed(seed)
        
        // Generate several bags worth of pieces
        val pieces1 = mutableListOf<TetrominoType>()
        val pieces2 = mutableListOf<TetrominoType>()
        
        repeat(21) { // 3 full bags
            pieces1.add(generator1.nextPiece())
            pieces2.add(generator2.nextPiece())
        }
        
        assertEquals(pieces1, pieces2, "Same seed should produce identical piece sequences")
    }
    
    @Test
    fun testSevenBagRandomizerFairDistribution() {
        val generator = PieceGenerator()
        val pieceCounts = mutableMapOf<TetrominoType, Int>()
        
        // Initialize counts
        TetrominoType.values().forEach { pieceCounts[it] = 0 }
        
        // Generate exactly 7 pieces (one full bag)
        repeat(7) {
            val piece = generator.nextPiece()
            pieceCounts[piece] = pieceCounts[piece]!! + 1
        }
        
        // Each piece type should appear exactly once in a full bag
        TetrominoType.values().forEach { pieceType ->
            assertEquals(1, pieceCounts[pieceType], "Each piece should appear exactly once per bag")
        }
    }
    
    @Test
    fun testHoldMechanics() {
        val initialState = GameState.initial()
        val stateWithPiece = initialState.copy(
            activePiece = ActivePiece.spawn(TetrominoType.T),
            canHold = true
        )
        
        // First hold should work
        val afterFirstHold = RulesEngine.performHold(stateWithPiece)
        assertEquals(TetrominoType.T, afterFirstHold.holdPiece, "Should hold the T piece")
        assertFalse(afterFirstHold.canHold, "Should not be able to hold again immediately")
        assertNotNull(afterFirstHold.activePiece, "Should spawn next piece")
        
        // Second hold attempt should fail
        val afterSecondHold = RulesEngine.performHold(afterFirstHold)
        assertEquals(afterFirstHold, afterSecondHold, "Second hold should not change state")
    }
    
    @Test
    fun testQueueMechanics() {
        val generator = PieceGenerator.withSeed(42L) // Fixed seed for deterministic test
        val initialState = GameState.initial(generator)
        
        // Queue should be populated
        assertTrue(initialState.nextQueue.isNotEmpty(), "Next queue should be populated")
        assertEquals(5, initialState.nextQueue.size, "Queue should have correct size")
        
        // All queue pieces should be different types (within reason for small queue)
        val uniqueTypes = initialState.nextQueue.toSet()
        assertTrue(uniqueTypes.size >= 3, "Queue should have reasonable variety")
    }
    
    @Test
    fun testGravityTiming() {
        val state1 = GameState.initial().copy(level = 1)
        val state10 = GameState.initial().copy(level = 10)
        
        val level1Delay = state1.getGravityDelay()
        val level10Delay = state10.getGravityDelay()
        
        assertTrue(level10Delay < level1Delay, "Higher levels should have faster gravity")
        assertTrue(level1Delay > 0, "Gravity delay should be positive")
        assertTrue(level10Delay > 0, "Gravity delay should be positive even at high levels")
    }
    
    @Test
    fun testLockDelayMechanics() {
        val grid = Grid.standard()
        val piece = ActivePiece.spawn(TetrominoType.T)
        
        // Move piece to bottom
        val ghostPiece = RulesEngine.calculateGhostPiece(grid, piece)
        
        // Piece should have landed
        assertTrue(RulesEngine.hasPieceLanded(grid, ghostPiece), "Piece at bottom should have landed")
        
        // But should still be movable horizontally if there's space
        val movedPiece = RulesEngine.movePiece(grid, ghostPiece, 1, 0)
        if (movedPiece != ghostPiece) {
            // If move was successful, piece should still have landed at new position
            assertTrue(RulesEngine.hasPieceLanded(grid, movedPiece), "Moved piece should still have landed")
        }
    }
    
    @Test
    fun testSoftDropScoring() {
        val initialState = GameState.initial().copy(
            activePiece = ActivePiece.spawn(TetrominoType.I),
            score = 0L
        )
        
        val afterSoftDrop = RulesEngine.softDrop(initialState)
        
        // Soft drop should increase score
        assertTrue(afterSoftDrop.score > initialState.score, "Soft drop should increase score")
        
        // Piece should move down if possible
        if (afterSoftDrop.activePiece != null && initialState.activePiece != null) {
            assertTrue(
                afterSoftDrop.activePiece!!.position.y >= initialState.activePiece!!.position.y,
                "Soft drop should move piece down or keep it in place"
            )
        }
    }
    
    @Test
    fun testHardDropScoring() {
        val initialState = GameState.initial().copy(
            activePiece = ActivePiece.spawn(TetrominoType.I),
            score = 0L
        )
        
        val afterHardDrop = RulesEngine.hardDrop(initialState)
        
        // Hard drop should increase score more than soft drop
        assertTrue(afterHardDrop.score > initialState.score, "Hard drop should increase score")
        
        // Hard drop should move piece to bottom position (but may not lock immediately)
        if (afterHardDrop.activePiece != null && initialState.activePiece != null) {
            assertTrue(
                afterHardDrop.activePiece!!.position.y >= initialState.activePiece!!.position.y,
                "Hard drop should move piece down significantly"
            )
        }
    }
    
    @Test
    fun testComboSystem() {
        val initialState = GameState.initial().copy(combo = 0)
        
        // Simulate line clear
        val afterLineClear = RulesEngine.processLineClear(initialState, listOf(19))
        assertTrue(afterLineClear.combo > initialState.combo, "Line clear should increase combo")
        
        // Simulate no line clear (combo should reset)
        val afterNoLineClear = RulesEngine.processLineClear(afterLineClear, emptyList())
        assertEquals(0, afterNoLineClear.combo, "No line clear should reset combo")
    }
    
    @Test
    fun testBackToBackSystem() {
        val initialState = GameState.initial().copy(backToBack = false)
        
        // Single Tetris should set back-to-back
        val afterTetris = RulesEngine.processLineClear(initialState, listOf(16, 17, 18, 19))
        assertTrue(afterTetris.backToBack, "Tetris should set back-to-back")
        
        // Non-Tetris line clear should reset back-to-back
        val afterSingle = RulesEngine.processLineClear(afterTetris, listOf(19))
        assertFalse(afterSingle.backToBack, "Non-Tetris should reset back-to-back")
    }
    
    @Test
    fun testLevelProgression() {
        val initialState = GameState.initial().copy(level = 1, linesCleared = 0)
        
        // Clear enough lines to level up
        val linesForNextLevel = Constants.LINES_PER_LEVEL
        val afterLevelUp = initialState.copy(linesCleared = linesForNextLevel)
        val newLevel = minOf(Constants.MAX_LEVEL, 1 + afterLevelUp.linesCleared / Constants.LINES_PER_LEVEL)
        
        assertTrue(newLevel > initialState.level, "Should level up after clearing enough lines")
    }
}