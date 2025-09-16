package org.example.ketris.core

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

/**
 * Game engine facade that manages the main game loop, timing, and state updates.
 * Uses MVI/Redux pattern with centralized state management through GameReducer.
 * Provides a clean interface for UI interaction through actions and state flow.
 */
class GameEngine(
    private val configuration: Configuration = Configuration.default(),
    private val inputProcessor: InputProcessor = InputProcessor()
) {
    private val _gameState = MutableStateFlow(GameState.initial())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
    
    private var gameJob: Job? = null
    private var lastGravityTime = 0L
    private var lastInputUpdateTime = 0L
    private var lockDelayStartTime = 0L
    private var isLockDelayActive = false
    
    /**
     * Dispatch an action to update the game state through the reducer.
     * This is the central method for all state changes.
     */
    fun dispatch(action: GameAction) {
        val currentState = _gameState.value
        val newState = GameReducer.reduce(currentState, action)
        
        // Reset lock delay if piece moved or rotated
        if (newState.activePiece != currentState.activePiece && newState.activePiece != null) {
            resetLockDelay()
        }
        
        _gameState.value = newState
    }
    
    // Public action dispatch methods for UI interaction
    
    /**
     * Move the active piece left.
     */
    fun moveLeft() {
        val status = _gameState.value.status
        if (status == GameStatus.RUNNING) {
            dispatch(GameAction.MoveLeft)
        }
    }
    
    /**
     * Move the active piece right.
     */
    fun moveRight() {
        val status = _gameState.value.status
        if (status == GameStatus.RUNNING) {
            dispatch(GameAction.MoveRight)
        }
    }
    
    /**
     * Rotate the active piece clockwise.
     */
    fun rotateClockwise() {
        val status = _gameState.value.status
        if (status == GameStatus.RUNNING) {
            dispatch(GameAction.RotateClockwise)
        }
    }
    
    /**
     * Rotate the active piece counter-clockwise.
     */
    fun rotateCounterClockwise() {
        val status = _gameState.value.status
        if (status == GameStatus.RUNNING) {
            dispatch(GameAction.RotateCounterClockwise)
        }
    }
    
    /**
     * Rotate the active piece 180 degrees.
     */
    fun rotate180() {
        val status = _gameState.value.status
        if (status == GameStatus.RUNNING) {
            dispatch(GameAction.Rotate180)
        }
    }
    
    /**
     * Perform a soft drop.
     */
    fun softDrop() {
        val status = _gameState.value.status
        if (status == GameStatus.RUNNING) {
            dispatch(GameAction.SoftDrop)
        }
    }
    
    /**
     * Perform a hard drop.
     */
    fun hardDrop() {
        val status = _gameState.value.status
        if (status == GameStatus.RUNNING) {
            dispatch(GameAction.HardDrop)
        }
    }
    
    /**
     * Hold the current piece.
     */
    fun hold() {
        val status = _gameState.value.status
        if (status == GameStatus.RUNNING) {
            dispatch(GameAction.Hold)
        }
    }
    
    /**
     * Start the game loop. This begins the tick-based updates.
     */
    fun start() {
        stop() // Stop any existing game loop
        
        gameJob = CoroutineScope(Dispatchers.Default).launch {
            gameLoop()
        }
    }
    
    /**
     * Stop the game loop.
     */
    fun stop() {
        gameJob?.cancel()
        gameJob = null
    }
    
    /**
     * Process an input event immediately.
     */
    fun processInput(event: InputEvent) {
        // Don't process input if game is paused or over
        val status = _gameState.value.status
        if (status == GameStatus.GAME_OVER || status == GameStatus.PAUSED) {
            return
        }
        
        // Get intents from input processor and convert to actions
        val intentsToExecute = inputProcessor.getIntentsFromEvent(event)
        for (intent in intentsToExecute) {
            val action = GameReducer.inputIntentToAction(intent)
            dispatch(action)
        }
    }
    
    /**
     * Pause the game.
     */
    fun pause() {
        dispatch(GameAction.Pause)
        inputProcessor.clearAllInputs()
    }
    
    /**
     * Resume the game.
     */
    fun resume() {
        dispatch(GameAction.Resume)
        // Reset timing to prevent sudden jumps
        resetTimers()
    }
    
    /**
     * Toggle pause state.
     */
    fun togglePause() {
        when (_gameState.value.status) {
            GameStatus.RUNNING -> pause()
            GameStatus.PAUSED -> resume()
            GameStatus.GAME_OVER -> { /* No action */ }
        }
    }
    
    /**
     * Restart the game with a fresh state.
     */
    fun restart() {
        dispatch(GameAction.Restart)
        resetTimers()
        if (gameJob?.isActive != true) {
            start()
        }
    }
    
    /**
     * Main game loop that runs continuously while the game is active.
     */
    private suspend fun gameLoop() {
        var lastFrameTime = System.currentTimeMillis()
        
        while (currentCoroutineContext().isActive) {
            val currentTime = System.currentTimeMillis()
            val deltaTime = currentTime - lastFrameTime
            lastFrameTime = currentTime
            
            val currentState = _gameState.value
            
            // Only update if game is running
            if (currentState.status == GameStatus.RUNNING) {
                // Update input timing (DAS/ARR)
                if (currentTime - lastInputUpdateTime >= 16) { // ~60 FPS for input
                    updateInputTiming(currentTime)
                    lastInputUpdateTime = currentTime
                }
                
                // Handle gravity
                updateGravityTiming(currentTime)
                
                // Handle lock delay
                updateLockDelayTiming(currentTime)
            }
            
            // Target ~60 FPS (16.67ms per frame)
            delay(16)
        }
    }
    
    /**
     * Update input timing (DAS/ARR) and dispatch resulting actions.
     */
    private fun updateInputTiming(currentTime: Long) {
        val intentsToExecute = inputProcessor.getTimingIntents(currentTime)
        
        for (intent in intentsToExecute) {
            val action = GameReducer.inputIntentToAction(intent)
            dispatch(action)
        }
    }
    
    /**
     * Update gravity timing and apply gravity when needed.
     */
    private fun updateGravityTiming(currentTime: Long) {
        val gameState = _gameState.value
        val activePiece = gameState.activePiece ?: return
        
        val gravityDelay = gameState.getGravityDelay()
        
        if (currentTime - lastGravityTime >= gravityDelay) {
            lastGravityTime = currentTime
            
            // Check if piece can fall
            val pieceAfterGravity = RulesEngine.movePiece(gameState.grid, activePiece, 0, 1)
            
            if (pieceAfterGravity != activePiece) {
                // Piece can fall - apply gravity through reducer
                resetLockDelay()
                dispatch(GameAction.ApplyGravity)
            } else {
                // Piece has landed, start lock delay if not already active
                if (!isLockDelayActive) {
                    startLockDelay(currentTime)
                }
            }
        }
    }
    
    /**
     * Update lock delay timing and lock piece when delay expires.
     */
    private fun updateLockDelayTiming(currentTime: Long) {
        if (!isLockDelayActive) return
        
        val gameState = _gameState.value
        val activePiece = gameState.activePiece ?: return
        
        // Check if piece can still fall (lock delay should be cancelled)
        val pieceAfterGravity = RulesEngine.movePiece(gameState.grid, activePiece, 0, 1)
        if (pieceAfterGravity != activePiece) {
            // Piece can fall again, cancel lock delay
            resetLockDelay()
            return
        }
        
        // Check if lock delay has expired
        if (currentTime - lockDelayStartTime >= configuration.lockDelay) {
            // Lock the piece and spawn next through reducer
            resetLockDelay()
            dispatch(GameAction.LockPiece)
        }
    }
    
    /**
     * Start the lock delay timer.
     */
    private fun startLockDelay(currentTime: Long) {
        isLockDelayActive = true
        lockDelayStartTime = currentTime
    }
    
    /**
     * Reset the lock delay timer.
     */
    private fun resetLockDelay() {
        isLockDelayActive = false
        lockDelayStartTime = 0L
    }
    
    /**
     * Reset all timing-related variables.
     */
    private fun resetTimers() {
        val currentTime = System.currentTimeMillis()
        lastGravityTime = currentTime
        lastInputUpdateTime = currentTime
        resetLockDelay()
    }
    
    /**
     * Get debug information about the game engine state.
     */
    fun getDebugInfo(): String {
        val currentTime = System.currentTimeMillis()
        val gameState = _gameState.value
        
        return buildString {
            appendLine("=== Game Engine Debug Info ===")
            appendLine("Game Status: ${gameState.status}")
            appendLine("Level: ${gameState.level}")
            appendLine("Score: ${gameState.score}")
            appendLine("Lines Cleared: ${gameState.linesCleared}")
            appendLine("Active Piece: ${gameState.activePiece?.type}")
            appendLine("Gravity Delay: ${gameState.getGravityDelay()}ms")
            appendLine("Time since last gravity: ${currentTime - lastGravityTime}ms")
            appendLine("Lock delay active: $isLockDelayActive")
            if (isLockDelayActive) {
                appendLine("Lock delay remaining: ${configuration.lockDelay - (currentTime - lockDelayStartTime)}ms")
            }
            appendLine("Game loop active: ${gameJob?.isActive == true}")
            appendLine()
            append(inputProcessor.getDebugInfo())
        }
    }
}