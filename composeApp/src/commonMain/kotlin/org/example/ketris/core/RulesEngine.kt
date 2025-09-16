package org.example.ketris.core

/**
 * Pure functions implementing the core Tetris game rules.
 * All functions are stateless and return new state objects.
 */
object RulesEngine {
    
    /**
     * Check if a piece at a given position and rotation would collide with the grid or boundaries.
     */
    fun isValidPosition(grid: Grid, piece: ActivePiece): Boolean {
        val positions = piece.getAbsolutePositions()
        
        return positions.all { pos ->
            // Check bounds
            if (pos.x < 0 || pos.x >= grid.width || pos.y >= grid.height) {
                return false
            }
            
            // Allow pieces to be above the visible area (in hidden rows)
            if (pos.y < 0) {
                return true
            }
            
            // Check if cell is empty
            grid.isEmpty(pos.x, pos.y)
        }
    }
    
    /**
     * Attempt to spawn a new piece. Returns null if spawn position is blocked (game over).
     */
    fun spawnPiece(grid: Grid, pieceType: TetrominoType): ActivePiece? {
        val piece = ActivePiece.spawn(pieceType)
        
        return if (isValidPosition(grid, piece)) {
            piece
        } else {
            null // Game over - cannot spawn
        }
    }
    
    /**
     * Attempt to move a piece by the given offset.
     * Returns the moved piece if valid, or the original piece if invalid.
     */
    fun movePiece(grid: Grid, piece: ActivePiece, dx: Int, dy: Int): ActivePiece {
        val newPiece = piece.move(dx, dy)
        
        return if (isValidPosition(grid, newPiece)) {
            newPiece
        } else {
            piece
        }
    }
    
    /**
     * Attempt to rotate a piece using SRS wall kicks.
     * Returns the rotated piece if successful, or the original piece if all kicks fail.
     */
    fun rotatePiece(grid: Grid, piece: ActivePiece, clockwise: Boolean): ActivePiece {
        val targetRotation = if (clockwise) {
            SRS.rotateClockwise(piece.rotation)
        } else {
            SRS.rotateCounterClockwise(piece.rotation)
        }
        
        // Get wall kick offsets to try
        val wallKicks = SRS.getWallKicks(piece.type, piece.rotation, targetRotation)
        
        // Try each wall kick offset
        for (kick in wallKicks) {
            val testPiece = ActivePiece(
                type = piece.type,
                rotation = targetRotation,
                position = Point(piece.position.x + kick.x, piece.position.y + kick.y)
            )
            
            if (isValidPosition(grid, testPiece)) {
                return testPiece
            }
        }
        
        // All kicks failed, return original piece
        return piece
    }
    
    /**
     * Calculate the ghost piece position (where the piece would land if hard dropped).
     */
    fun calculateGhostPiece(grid: Grid, piece: ActivePiece): ActivePiece {
        var ghostPiece = piece
        
        // Keep moving down until we hit something
        while (true) {
            val testPiece = ghostPiece.move(0, 1)
            if (isValidPosition(grid, testPiece)) {
                ghostPiece = testPiece
            } else {
                break
            }
        }
        
        return ghostPiece
    }
    
    /**
     * Lock a piece into the grid, returning the new grid with the piece's cells filled.
     */
    fun lockPiece(grid: Grid, piece: ActivePiece): Grid {
        var newGrid = grid
        val positions = piece.getAbsolutePositions()
        
        for (pos in positions) {
            if (pos.y >= 0 && pos.y < grid.height && pos.x >= 0 && pos.x < grid.width) {
                newGrid = newGrid.setCell(pos.x, pos.y, Cell.filled(piece.type))
            }
        }
        
        return newGrid
    }
    
    /**
     * Check for completed lines and return their row indices.
     */
    fun findCompletedLines(grid: Grid): List<Int> {
        val completedLines = mutableListOf<Int>()
        
        for (y in 0 until grid.height) {
            val isComplete = (0 until grid.width).all { x ->
                !grid.isEmpty(x, y)
            }
            
            if (isComplete) {
                completedLines.add(y)
            }
        }
        
        return completedLines
    }
    
    /**
     * Clear completed lines from the grid and compact remaining lines.
     */
    fun clearLines(grid: Grid, linesToClear: List<Int>): Grid {
        if (linesToClear.isEmpty()) return grid
        
        val sortedLines = linesToClear.sorted()
        var newCells = grid.cells.toMutableList()
        
        // Remove completed lines (from bottom to top to maintain indices)
        for (lineIndex in sortedLines.reversed()) {
            newCells.removeAt(lineIndex)
        }
        
        // Add empty lines at the top
        repeat(sortedLines.size) {
            val emptyLine = (0 until grid.width).map { Cell.EMPTY }
            newCells.add(0, emptyLine)
        }
        
        return Grid(grid.width, grid.height, newCells)
    }
    
    /**
     * Calculate score for line clears based on number of lines and level.
     */
    fun calculateLineScore(linesCleared: Int, level: Int, isBackToBack: Boolean): Int {
        val baseScore = when (linesCleared) {
            1 -> Constants.SINGLE_LINE_SCORE
            2 -> Constants.DOUBLE_LINE_SCORE
            3 -> Constants.TRIPLE_LINE_SCORE
            4 -> Constants.TETRIS_SCORE
            else -> 0
        }
        
        var score = baseScore * level
        
        // Back-to-back bonus for Tetrises
        if (isBackToBack && linesCleared == 4) {
            score = (score * 1.5).toInt()
        }
        
        return score
    }
    
    /**
     * Check if the current line clear should trigger back-to-back status.
     * Back-to-back applies to Tetrises and T-spins (T-spins not implemented yet).
     */
    fun isBackToBackEligible(linesCleared: Int): Boolean {
        return linesCleared == 4 // Tetris
    }
    
    /**
     * Calculate combo bonus score.
     */
    fun calculateComboScore(combo: Int, level: Int): Int {
        return if (combo > 0) {
            50 * combo * level
        } else {
            0
        }
    }
    
    /**
     * Check if the game is over (cannot spawn new piece).
     */
    fun isGameOver(grid: Grid, nextPieceType: TetrominoType): Boolean {
        return spawnPiece(grid, nextPieceType) == null
    }
    
    /**
     * Perform hold operation, swapping current piece with held piece.
     * Returns new game state with updated active piece, hold piece, and canHold flag.
     */
    fun performHold(gameState: GameState): GameState {
        if (!gameState.canHold || gameState.activePiece == null) {
            return gameState
        }
        
        val currentPiece = gameState.activePiece
        val newHoldPiece = currentPiece.type
        
        val newActivePiece = if (gameState.holdPiece != null) {
            // Swap with existing hold piece
            spawnPiece(gameState.grid, gameState.holdPiece)
        } else {
            // Take next piece from queue
            val nextPiece = gameState.nextQueue.firstOrNull()
            if (nextPiece != null) {
                val newQueue = gameState.nextQueue.drop(1) + gameState.pieceGenerator.nextPiece()
                val spawned = spawnPiece(gameState.grid, nextPiece)
                return gameState.copy(
                    activePiece = spawned,
                    holdPiece = newHoldPiece,
                    nextQueue = newQueue,
                    canHold = false
                )
            } else {
                null
            }
        }
        
        return gameState.copy(
            activePiece = newActivePiece,
            holdPiece = newHoldPiece,
            canHold = false
        )
    }
    
    /**
     * Process a complete line clear operation, updating score, level, and combo.
     */
    fun processLineClear(gameState: GameState, clearedLines: List<Int>): GameState {
        if (clearedLines.isEmpty()) {
            // No lines cleared, reset combo
            return gameState.copy(combo = 0)
        }
        
        val linesCount = clearedLines.size
        val newGrid = clearLines(gameState.grid, clearedLines)
        val newLinesCleared = gameState.linesCleared + linesCount
        val newLevel = minOf(Constants.MAX_LEVEL, 1 + newLinesCleared / Constants.LINES_PER_LEVEL)
        
        // Calculate scores
        val isB2BEligible = isBackToBackEligible(linesCount)
        val lineScore = calculateLineScore(linesCount, gameState.level, gameState.backToBack && isB2BEligible)
        val comboScore = calculateComboScore(gameState.combo, gameState.level)
        val newScore = gameState.score + lineScore + comboScore
        
        // Update combo and back-to-back
        val newCombo = gameState.combo + 1
        val newBackToBack = if (isB2BEligible) {
            true
        } else if (linesCount > 0) {
            false // Reset B2B if lines cleared but not B2B eligible
        } else {
            gameState.backToBack
        }
        
        return gameState.copy(
            grid = newGrid,
            score = newScore,
            level = newLevel,
            linesCleared = newLinesCleared,
            combo = newCombo,
            backToBack = newBackToBack
        )
    }
    
    /**
     * Lock the current piece and spawn the next one, handling line clears and game over.
     */
    fun lockAndSpawnNext(gameState: GameState): GameState {
        val activePiece = gameState.activePiece ?: return gameState
        
        // Lock the piece
        val gridWithPiece = lockPiece(gameState.grid, activePiece)
        
        // Check for line clears
        val completedLines = findCompletedLines(gridWithPiece)
        val stateAfterLineClear = processLineClear(
            gameState.copy(grid = gridWithPiece, activePiece = null),
            completedLines
        )
        
        // Spawn next piece
        val nextPieceType = stateAfterLineClear.nextQueue.firstOrNull()
        if (nextPieceType == null) {
            return stateAfterLineClear.copy(status = GameStatus.GAME_OVER)
        }
        
        val newActivePiece = spawnPiece(stateAfterLineClear.grid, nextPieceType)
        if (newActivePiece == null) {
            return stateAfterLineClear.copy(status = GameStatus.GAME_OVER)
        }
        
        // Update queue with new piece
        val newQueue = stateAfterLineClear.nextQueue.drop(1) + stateAfterLineClear.pieceGenerator.nextPiece()
        
        return stateAfterLineClear.copy(
            activePiece = newActivePiece,
            nextQueue = newQueue,
            canHold = true // Reset hold ability for new piece
        )
    }
    
    /**
     * Check if a piece has landed (cannot move down further).
     */
    fun hasPieceLanded(grid: Grid, piece: ActivePiece): Boolean {
        val testPiece = piece.move(0, 1)
        return !isValidPosition(grid, testPiece)
    }
    
    /**
     * Apply gravity to the active piece (move down by one row).
     * Returns updated game state with piece moved down, or locked if it cannot move.
     */
    fun applyGravity(gameState: GameState): GameState {
        val activePiece = gameState.activePiece ?: return gameState
        
        val movedPiece = movePiece(gameState.grid, activePiece, 0, 1)
        
        return if (movedPiece != activePiece) {
            // Piece moved successfully
            gameState.copy(activePiece = movedPiece)
        } else {
            // Piece cannot move down, it should be locked
            lockAndSpawnNext(gameState)
        }
    }
    
    /**
     * Perform hard drop - instantly drop piece to the bottom and lock it.
     */
    fun hardDrop(gameState: GameState): GameState {
        val activePiece = gameState.activePiece ?: return gameState
        
        val ghostPiece = calculateGhostPiece(gameState.grid, activePiece)
        val dropDistance = ghostPiece.position.y - activePiece.position.y
        val hardDropScore = dropDistance * Constants.HARD_DROP_POINTS
        
        val stateWithDroppedPiece = gameState.copy(
            activePiece = ghostPiece,
            score = gameState.score + hardDropScore
        )
        
        return lockAndSpawnNext(stateWithDroppedPiece)
    }
    
    /**
     * Perform soft drop - move piece down one row and award points.
     */
    fun softDrop(gameState: GameState): GameState {
        val activePiece = gameState.activePiece ?: return gameState
        
        val movedPiece = movePiece(gameState.grid, activePiece, 0, 1)
        
        return if (movedPiece != activePiece) {
            // Piece moved successfully, award soft drop points
            gameState.copy(
                activePiece = movedPiece,
                score = gameState.score + Constants.SOFT_DROP_POINTS
            )
        } else {
            // Piece cannot move down
            gameState
        }
    }
}