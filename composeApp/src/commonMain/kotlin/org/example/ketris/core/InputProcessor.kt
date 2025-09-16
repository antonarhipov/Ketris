package org.example.ketris.core

/**
 * Platform-agnostic input processor that integrates InputManager with GameState and RulesEngine.
 * Handles the execution of input intents and updates the game state accordingly.
 */
class InputProcessor(
    private val inputManager: InputManager = InputManager()
) {
    
    /**
     * Process an input event and return the updated game state.
     * This handles immediate input responses.
     */
    fun processInputEvent(gameState: GameState, event: InputEvent): GameState {
        // Don't process input if game is over
        if (gameState.status == GameStatus.GAME_OVER) {
            return gameState
        }
        
        val intentsToExecute = inputManager.processInput(event)
        return executeIntents(gameState, intentsToExecute)
    }
    
    /**
     * Update input timing and return the updated game state.
     * This handles DAS/ARR repeat timing and should be called regularly.
     */
    fun updateInputTiming(gameState: GameState, currentTime: Long): GameState {
        // Don't process input if game is paused or over
        if (gameState.status != GameStatus.RUNNING) {
            return gameState
        }
        
        val intentsToExecute = inputManager.update(currentTime)
        return executeIntents(gameState, intentsToExecute)
    }
    
    /**
     * Execute a list of input intents and return the updated game state.
     */
    private fun executeIntents(gameState: GameState, intents: List<InputIntent>): GameState {
        var currentState = gameState
        
        for (intent in intents) {
            currentState = executeIntent(currentState, intent)
        }
        
        return currentState
    }
    
    /**
     * Execute a single input intent and return the updated game state.
     */
    private fun executeIntent(gameState: GameState, intent: InputIntent): GameState {
        return when (intent) {
            InputIntent.Left -> {
                gameState.activePiece?.let { piece ->
                    val newPiece = RulesEngine.movePiece(gameState.grid, piece, -1, 0)
                    if (newPiece != piece) {
                        gameState.copy(activePiece = newPiece)
                    } else {
                        gameState
                    }
                } ?: gameState
            }
            
            InputIntent.Right -> {
                gameState.activePiece?.let { piece ->
                    val newPiece = RulesEngine.movePiece(gameState.grid, piece, 1, 0)
                    if (newPiece != piece) {
                        gameState.copy(activePiece = newPiece)
                    } else {
                        gameState
                    }
                } ?: gameState
            }
            
            InputIntent.RotateCW -> {
                gameState.activePiece?.let { piece ->
                    val newPiece = RulesEngine.rotatePiece(gameState.grid, piece, clockwise = true)
                    if (newPiece != piece) {
                        gameState.copy(activePiece = newPiece)
                    } else {
                        gameState
                    }
                } ?: gameState
            }
            
            InputIntent.RotateCCW -> {
                gameState.activePiece?.let { piece ->
                    val newPiece = RulesEngine.rotatePiece(gameState.grid, piece, clockwise = false)
                    if (newPiece != piece) {
                        gameState.copy(activePiece = newPiece)
                    } else {
                        gameState
                    }
                } ?: gameState
            }
            
            InputIntent.Rotate180 -> {
                // 180-degree rotation: rotate twice in the same direction
                gameState.activePiece?.let { piece ->
                    val firstRotation = RulesEngine.rotatePiece(gameState.grid, piece, clockwise = true)
                    val secondRotation = RulesEngine.rotatePiece(gameState.grid, firstRotation, clockwise = true)
                    if (secondRotation != piece) {
                        gameState.copy(activePiece = secondRotation)
                    } else {
                        gameState
                    }
                } ?: gameState
            }
            
            InputIntent.SoftDrop -> {
                RulesEngine.softDrop(gameState)
            }
            
            InputIntent.HardDrop -> {
                RulesEngine.hardDrop(gameState)
            }
            
            InputIntent.Hold -> {
                if (gameState.canHold) {
                    RulesEngine.performHold(gameState)
                } else {
                    gameState
                }
            }
            
            InputIntent.Pause -> {
                when (gameState.status) {
                    GameStatus.RUNNING -> {
                        // Pause the game and clear input state
                        inputManager.clearAll()
                        gameState.copy(status = GameStatus.PAUSED)
                    }
                    GameStatus.PAUSED -> {
                        // Resume the game
                        gameState.copy(status = GameStatus.RUNNING)
                    }
                    GameStatus.GAME_OVER -> {
                        // No action when game is over
                        gameState
                    }
                }
            }
        }
    }
    
    /**
     * Check if an input is currently held down.
     */
    fun isInputHeld(intent: InputIntent): Boolean = inputManager.isHeld(intent)
    
    /**
     * Clear all held inputs (useful for game state transitions).
     */
    fun clearAllInputs() = inputManager.clearAll()
    
    /**
     * Get debug information about the input system.
     */
    fun getDebugInfo(): String = inputManager.getDebugInfo()
    
    /**
     * Get timing-based input intents (for DAS/ARR processing).
     */
    fun getTimingIntents(currentTime: Long): List<InputIntent> {
        return inputManager.update(currentTime)
    }
    
    /**
     * Get input intents from an input event (for immediate processing).
     */
    fun getIntentsFromEvent(event: InputEvent): List<InputIntent> {
        return inputManager.processInput(event)
    }
}