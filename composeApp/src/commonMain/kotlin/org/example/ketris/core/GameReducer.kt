package org.example.ketris.core

/**
 * Pure reducer function that handles all game state transitions.
 * Takes the current state and an action, returns a new state.
 * This is the heart of the MVI/Redux architecture.
 */
object GameReducer {
    
    /**
     * Main reducer function that processes actions and returns new state.
     */
    fun reduce(state: GameState, action: GameAction): GameState {
        // Don't process most actions if game is over (except restart and system actions)
        if (state.status == GameStatus.GAME_OVER && 
            action !is GameAction.Restart && 
            action !is GameAction.UpdateScore && 
            action !is GameAction.UpdateLevel && 
            action !is GameAction.UpdateCombo && 
            action !is GameAction.UpdateBackToBack) {
            return state
        }
        
        return when (action) {
            // Input-driven movement actions
            GameAction.MoveLeft -> {
                state.activePiece?.let { piece ->
                    val newPiece = RulesEngine.movePiece(state.grid, piece, -1, 0)
                    if (newPiece != piece) {
                        state.copy(activePiece = newPiece)
                    } else {
                        state
                    }
                } ?: state
            }
            
            GameAction.MoveRight -> {
                state.activePiece?.let { piece ->
                    val newPiece = RulesEngine.movePiece(state.grid, piece, 1, 0)
                    if (newPiece != piece) {
                        state.copy(activePiece = newPiece)
                    } else {
                        state
                    }
                } ?: state
            }
            
            // Rotation actions
            GameAction.RotateClockwise -> {
                state.activePiece?.let { piece ->
                    val newPiece = RulesEngine.rotatePiece(state.grid, piece, clockwise = true)
                    if (newPiece != piece) {
                        state.copy(activePiece = newPiece)
                    } else {
                        state
                    }
                } ?: state
            }
            
            GameAction.RotateCounterClockwise -> {
                state.activePiece?.let { piece ->
                    val newPiece = RulesEngine.rotatePiece(state.grid, piece, clockwise = false)
                    if (newPiece != piece) {
                        state.copy(activePiece = newPiece)
                    } else {
                        state
                    }
                } ?: state
            }
            
            GameAction.Rotate180 -> {
                state.activePiece?.let { piece ->
                    val firstRotation = RulesEngine.rotatePiece(state.grid, piece, clockwise = true)
                    val secondRotation = RulesEngine.rotatePiece(state.grid, firstRotation, clockwise = true)
                    if (secondRotation != piece) {
                        state.copy(activePiece = secondRotation)
                    } else {
                        state
                    }
                } ?: state
            }
            
            // Drop actions
            GameAction.SoftDrop -> {
                RulesEngine.softDrop(state)
            }
            
            GameAction.HardDrop -> {
                RulesEngine.hardDrop(state)
            }
            
            // Hold action
            GameAction.Hold -> {
                if (state.canHold) {
                    RulesEngine.performHold(state)
                } else {
                    state
                }
            }
            
            // Game state actions
            GameAction.Pause -> {
                if (state.status == GameStatus.RUNNING) {
                    state.copy(status = GameStatus.PAUSED)
                } else {
                    state
                }
            }
            
            GameAction.Resume -> {
                if (state.status == GameStatus.PAUSED) {
                    state.copy(status = GameStatus.RUNNING)
                } else {
                    state
                }
            }
            
            GameAction.Restart -> {
                GameState.initial(state.pieceGenerator)
            }
            
            // Time-driven actions
            GameAction.ApplyGravity -> {
                if (state.status == GameStatus.RUNNING) {
                    RulesEngine.applyGravity(state)
                } else {
                    state
                }
            }
            
            GameAction.LockPiece -> {
                if (state.status == GameStatus.RUNNING && state.activePiece != null) {
                    RulesEngine.lockAndSpawnNext(state)
                } else {
                    state
                }
            }
            
            // Internal game actions
            is GameAction.ProcessLineClear -> {
                val newState = RulesEngine.processLineClear(state, action.clearedLines)
                // Add line clear animation
                newState.copy(
                    lineClearAnimation = LineClearAnimation(
                        clearedLines = action.clearedLines,
                        startTime = System.currentTimeMillis()
                    )
                )
            }
            
            is GameAction.SpawnNextPiece -> {
                val spawnedPiece = RulesEngine.spawnPiece(state.grid, action.pieceType)
                if (spawnedPiece != null) {
                    state.copy(
                        activePiece = spawnedPiece,
                        canHold = true
                    )
                } else {
                    // Game over - couldn't spawn piece
                    state.copy(status = GameStatus.GAME_OVER)
                }
            }
            
            GameAction.CheckGameOver -> {
                val nextPieceType = state.nextQueue.firstOrNull()
                if (nextPieceType != null && RulesEngine.isGameOver(state.grid, nextPieceType)) {
                    state.copy(status = GameStatus.GAME_OVER)
                } else {
                    state
                }
            }
            
            // System actions for direct state updates
            is GameAction.UpdateScore -> {
                state.copy(score = state.score + action.points)
            }
            
            is GameAction.UpdateLevel -> {
                val newState = state.copy(level = action.newLevel)
                // Add level up animation if level actually increased
                if (action.newLevel > state.level) {
                    newState.copy(
                        levelUpAnimation = LevelUpAnimation(
                            newLevel = action.newLevel,
                            startTime = System.currentTimeMillis()
                        )
                    )
                } else {
                    newState
                }
            }
            
            is GameAction.UpdateCombo -> {
                state.copy(combo = action.newCombo)
            }
            
            is GameAction.UpdateBackToBack -> {
                state.copy(backToBack = action.isBackToBack)
            }
        }
    }
    
    /**
     * Convenience function to reduce multiple actions in sequence.
     */
    fun reduceAll(state: GameState, actions: List<GameAction>): GameState {
        return actions.fold(state) { currentState, action ->
            reduce(currentState, action)
        }
    }
    
    /**
     * Convert InputIntent to GameAction for processing through the reducer.
     */
    fun inputIntentToAction(intent: InputIntent): GameAction {
        return when (intent) {
            InputIntent.Left -> GameAction.MoveLeft
            InputIntent.Right -> GameAction.MoveRight
            InputIntent.RotateCW -> GameAction.RotateClockwise
            InputIntent.RotateCCW -> GameAction.RotateCounterClockwise
            InputIntent.Rotate180 -> GameAction.Rotate180
            InputIntent.SoftDrop -> GameAction.SoftDrop
            InputIntent.HardDrop -> GameAction.HardDrop
            InputIntent.Hold -> GameAction.Hold
            InputIntent.Pause -> GameAction.Pause
        }
    }
}