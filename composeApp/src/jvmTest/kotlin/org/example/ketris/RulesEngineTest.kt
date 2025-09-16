package org.example.ketris

import org.example.ketris.core.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RulesEngineTest {
    
    @Test
    fun testSpawnPiece() {
        val grid = Grid.standard()
        val piece = RulesEngine.spawnPiece(grid, TetrominoType.T)
        
        assertNotNull(piece, "Should be able to spawn piece on empty grid")
        assertEquals(TetrominoType.T, piece.type)
        assertEquals(Constants.SPAWN_X, piece.position.x)
        assertEquals(Constants.SPAWN_Y, piece.position.y)
    }
    
    @Test
    fun testValidPosition() {
        val grid = Grid.standard()
        val piece = ActivePiece.spawn(TetrominoType.T)
        
        assertTrue(RulesEngine.isValidPosition(grid, piece), "Spawned piece should be in valid position")
        
        // Test piece outside bounds
        val outOfBoundsPiece = piece.withPosition(Point(-1, 0))
        assertFalse(RulesEngine.isValidPosition(grid, outOfBoundsPiece), "Piece outside left bound should be invalid")
        
        val rightOutOfBounds = piece.withPosition(Point(grid.width, 0))
        assertFalse(RulesEngine.isValidPosition(grid, rightOutOfBounds), "Piece outside right bound should be invalid")
    }
    
    @Test
    fun testMovePiece() {
        val grid = Grid.standard()
        val piece = ActivePiece.spawn(TetrominoType.T)
        
        // Test valid move
        val movedPiece = RulesEngine.movePiece(grid, piece, 1, 0)
        assertEquals(piece.position.x + 1, movedPiece.position.x, "Piece should move right")
        assertEquals(piece.position.y, movedPiece.position.y, "Y position should remain same")
        
        // Test invalid move (outside bounds)
        val invalidMove = RulesEngine.movePiece(grid, piece, -10, 0)
        assertEquals(piece.position, invalidMove.position, "Invalid move should return original position")
    }
    
    @Test
    fun testRotatePiece() {
        val grid = Grid.standard()
        val piece = ActivePiece.spawn(TetrominoType.T)
        
        // Test clockwise rotation
        val rotatedCW = RulesEngine.rotatePiece(grid, piece, clockwise = true)
        assertEquals((piece.rotation + 1) % 4, rotatedCW.rotation, "Should rotate clockwise")
        
        // Test counter-clockwise rotation
        val rotatedCCW = RulesEngine.rotatePiece(grid, piece, clockwise = false)
        assertEquals((piece.rotation + 3) % 4, rotatedCCW.rotation, "Should rotate counter-clockwise")
    }
    
    @Test
    fun testGhostPiece() {
        val grid = Grid.standard()
        val piece = ActivePiece.spawn(TetrominoType.I)
        
        val ghostPiece = RulesEngine.calculateGhostPiece(grid, piece)
        
        assertTrue(ghostPiece.position.y > piece.position.y, "Ghost piece should be below original piece")
        assertEquals(piece.position.x, ghostPiece.position.x, "Ghost piece should have same X position")
        assertEquals(piece.type, ghostPiece.type, "Ghost piece should have same type")
        assertEquals(piece.rotation, ghostPiece.rotation, "Ghost piece should have same rotation")
    }
    
    @Test
    fun testLockPiece() {
        val grid = Grid.standard()
        val piece = ActivePiece.spawn(TetrominoType.O)
        
        val gridWithPiece = RulesEngine.lockPiece(grid, piece)
        
        // Check that piece positions are now filled
        val positions = piece.getAbsolutePositions()
        for (pos in positions) {
            if (pos.y >= 0 && pos.y < grid.height && pos.x >= 0 && pos.x < grid.width) {
                val cell = gridWithPiece.getCell(pos.x, pos.y)
                assertNotNull(cell, "Cell should exist")
                assertFalse(cell.isEmpty, "Cell should be filled after locking piece")
                assertEquals(TetrominoType.O, cell.type, "Cell should contain the locked piece type")
            }
        }
    }
    
    @Test
    fun testFindCompletedLines() {
        // Create a grid with one completed line at the bottom
        val cells = mutableListOf<List<Cell>>()
        
        // Add empty rows
        repeat(Constants.BOARD_TOTAL_HEIGHT - 1) {
            cells.add((0 until Constants.BOARD_WIDTH).map { Cell.EMPTY })
        }
        
        // Add one completed line at the bottom
        cells.add((0 until Constants.BOARD_WIDTH).map { Cell.filled(TetrominoType.I) })
        
        val grid = Grid(Constants.BOARD_WIDTH, Constants.BOARD_TOTAL_HEIGHT, cells)
        val completedLines = RulesEngine.findCompletedLines(grid)
        
        assertEquals(1, completedLines.size, "Should find one completed line")
        assertEquals(Constants.BOARD_TOTAL_HEIGHT - 1, completedLines[0], "Completed line should be at bottom")
    }
    
    @Test
    fun testClearLines() {
        // Create a grid with one completed line
        val cells = mutableListOf<List<Cell>>()
        
        // Add empty rows
        repeat(Constants.BOARD_TOTAL_HEIGHT - 1) {
            cells.add((0 until Constants.BOARD_WIDTH).map { Cell.EMPTY })
        }
        
        // Add one completed line at the bottom
        cells.add((0 until Constants.BOARD_WIDTH).map { Cell.filled(TetrominoType.I) })
        
        val grid = Grid(Constants.BOARD_WIDTH, Constants.BOARD_TOTAL_HEIGHT, cells)
        val clearedGrid = RulesEngine.clearLines(grid, listOf(Constants.BOARD_TOTAL_HEIGHT - 1))
        
        // Bottom row should now be empty
        for (x in 0 until Constants.BOARD_WIDTH) {
            assertTrue(clearedGrid.isEmpty(x, Constants.BOARD_TOTAL_HEIGHT - 1), "Bottom row should be empty after clearing")
        }
    }
    
    @Test
    fun testHasPieceLanded() {
        val grid = Grid.standard()
        val piece = ActivePiece.spawn(TetrominoType.T)
        
        // Piece at spawn should not have landed
        assertFalse(RulesEngine.hasPieceLanded(grid, piece), "Piece at spawn should not have landed")
        
        // Move piece to bottom and test
        val ghostPiece = RulesEngine.calculateGhostPiece(grid, piece)
        assertTrue(RulesEngine.hasPieceLanded(grid, ghostPiece), "Piece at bottom should have landed")
    }
    
    @Test
    fun testCalculateLineScore() {
        val level = 1
        
        assertEquals(Constants.SINGLE_LINE_SCORE * level, RulesEngine.calculateLineScore(1, level, false))
        assertEquals(Constants.DOUBLE_LINE_SCORE * level, RulesEngine.calculateLineScore(2, level, false))
        assertEquals(Constants.TRIPLE_LINE_SCORE * level, RulesEngine.calculateLineScore(3, level, false))
        assertEquals(Constants.TETRIS_SCORE * level, RulesEngine.calculateLineScore(4, level, false))
        
        // Test back-to-back bonus for Tetris
        val tetrisScore = Constants.TETRIS_SCORE * level
        val b2bTetrisScore = (tetrisScore * 1.5).toInt()
        assertEquals(b2bTetrisScore, RulesEngine.calculateLineScore(4, level, true))
    }
}