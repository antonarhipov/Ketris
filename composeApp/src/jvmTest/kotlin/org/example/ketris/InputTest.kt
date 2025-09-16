package org.example.ketris

import org.example.ketris.core.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests for input handling, key bindings, and pause/resume functionality.
 */
class InputTest {
    
    @Test
    fun testKeyBindingToInputIntent() {
        // Test that input intents are correctly converted to game actions
        assertEquals(GameAction.MoveLeft, GameReducer.inputIntentToAction(InputIntent.Left))
        assertEquals(GameAction.MoveRight, GameReducer.inputIntentToAction(InputIntent.Right))
        assertEquals(GameAction.RotateClockwise, GameReducer.inputIntentToAction(InputIntent.RotateCW))
        assertEquals(GameAction.RotateCounterClockwise, GameReducer.inputIntentToAction(InputIntent.RotateCCW))
        assertEquals(GameAction.Rotate180, GameReducer.inputIntentToAction(InputIntent.Rotate180))
        assertEquals(GameAction.SoftDrop, GameReducer.inputIntentToAction(InputIntent.SoftDrop))
        assertEquals(GameAction.HardDrop, GameReducer.inputIntentToAction(InputIntent.HardDrop))
        assertEquals(GameAction.Hold, GameReducer.inputIntentToAction(InputIntent.Hold))
        assertEquals(GameAction.Pause, GameReducer.inputIntentToAction(InputIntent.Pause))
    }
    
    @Test
    fun testPauseResumeGameplay() {
        val gameEngine = GameEngine()
        val initialState = gameEngine.gameState.value
        
        // Game should start in running state
        assertEquals(GameStatus.RUNNING, initialState.status)
        
        // Pause the game
        gameEngine.pause()
        val pausedState = gameEngine.gameState.value
        assertEquals(GameStatus.PAUSED, pausedState.status)
        
        // Resume the game
        gameEngine.resume()
        val resumedState = gameEngine.gameState.value
        assertEquals(GameStatus.RUNNING, resumedState.status)
    }
    
    @Test
    fun testTogglePause() {
        val gameEngine = GameEngine()
        
        // Initially running
        assertEquals(GameStatus.RUNNING, gameEngine.gameState.value.status)
        
        // Toggle to pause
        gameEngine.togglePause()
        assertEquals(GameStatus.PAUSED, gameEngine.gameState.value.status)
        
        // Toggle back to running
        gameEngine.togglePause()
        assertEquals(GameStatus.RUNNING, gameEngine.gameState.value.status)
    }
    
    @Test
    fun testInputBlockedDuringPause() {
        val gameEngine = GameEngine()
        val initialState = gameEngine.gameState.value
        
        // Pause the game
        gameEngine.pause()
        
        // Try to move piece while paused
        val pausedState = gameEngine.gameState.value
        gameEngine.moveLeft()
        gameEngine.moveRight()
        gameEngine.rotateClockwise()
        
        val stateAfterInput = gameEngine.gameState.value
        
        // State should be unchanged (except for status)
        assertEquals(pausedState.activePiece, stateAfterInput.activePiece)
        assertEquals(pausedState.grid, stateAfterInput.grid)
        assertEquals(pausedState.score, stateAfterInput.score)
        assertEquals(GameStatus.PAUSED, stateAfterInput.status)
    }
    
    @Test
    fun testInputProcessorDASARR() {
        val inputProcessor = InputProcessor()
        val currentTime = System.currentTimeMillis()
        
        // Simulate key press
        val pressEvent = InputEvent(InputIntent.Left, InputState.PRESSED, currentTime)
        val initialIntents = inputProcessor.getIntentsFromEvent(pressEvent)
        
        // Should get immediate intent
        assertTrue(initialIntents.contains(InputIntent.Left), "Should get immediate left intent")
        
        // Simulate time passing for DAS
        val laterTime = currentTime + Constants.DAS_DELAY + 10
        val dasIntents = inputProcessor.getTimingIntents(laterTime)
        
        // Should get repeated intents after DAS delay
        assertTrue(dasIntents.isNotEmpty(), "Should get DAS intents after delay")
    }
    
    @Test
    fun testInputProcessorKeyRelease() {
        val inputProcessor = InputProcessor()
        val currentTime = System.currentTimeMillis()
        
        // Press and release key
        val pressEvent = InputEvent(InputIntent.Left, InputState.PRESSED, currentTime)
        val releaseEvent = InputEvent(InputIntent.Left, InputState.RELEASED, currentTime + 100)
        
        inputProcessor.getIntentsFromEvent(pressEvent)
        inputProcessor.getIntentsFromEvent(releaseEvent)
        
        // After release, should not get timing intents
        val laterTime = currentTime + Constants.DAS_DELAY + 100
        val timingIntents = inputProcessor.getTimingIntents(laterTime)
        
        assertFalse(timingIntents.contains(InputIntent.Left), "Should not get left intent after release")
    }
    
    @Test
    fun testGameEngineInputBlocking() {
        val gameEngine = GameEngine()
        
        // Stop the game engine to prevent background processing
        gameEngine.stop()
        
        // Force game over state
        gameEngine.dispatch(GameAction.CheckGameOver)
        var gameState = gameEngine.gameState.value
        
        // If not game over, force it by setting status
        if (gameState.status != GameStatus.GAME_OVER) {
            // Create a state that would cause game over
            val blockedGrid = Grid.standard()
            // Fill top rows to simulate blocked spawn
            val filledCells = blockedGrid.cells.toMutableList()
            for (x in 0 until blockedGrid.width) {
                filledCells[0] = filledCells[0].toMutableList().apply { 
                    set(x, Cell.filled(TetrominoType.I)) 
                }
            }
            val newGrid = Grid(blockedGrid.width, blockedGrid.height, filledCells)
            
            // Try to spawn a piece on blocked grid
            gameEngine.dispatch(GameAction.SpawnNextPiece(TetrominoType.I))
        }
        
        val finalState = gameEngine.gameState.value
        val initialActivePiece = finalState.activePiece
        val initialPosition = initialActivePiece?.position
        val initialRotation = initialActivePiece?.rotation
        
        // Try input actions - they should be blocked
        gameEngine.moveLeft()
        gameEngine.moveRight()
        gameEngine.rotateClockwise()
        gameEngine.hardDrop()
        
        val stateAfterInput = gameEngine.gameState.value
        val finalActivePiece = stateAfterInput.activePiece
        
        // Active piece position and rotation should be unchanged (type may change due to random generator)
        assertEquals(initialPosition, finalActivePiece?.position, "Active piece position should not change during game over")
        assertEquals(initialRotation, finalActivePiece?.rotation, "Active piece rotation should not change during game over")
    }
    
    @Test
    fun testRestartFunctionality() {
        val gameEngine = GameEngine()
        val initialState = gameEngine.gameState.value
        
        // Modify game state
        gameEngine.dispatch(GameAction.UpdateScore(1000))
        gameEngine.dispatch(GameAction.UpdateLevel(5))
        
        val modifiedState = gameEngine.gameState.value
        assertTrue(modifiedState.score > 0, "Score should be modified")
        assertTrue(modifiedState.level > 1, "Level should be modified")
        
        // Restart game
        gameEngine.restart()
        val restartedState = gameEngine.gameState.value
        
        // Should be back to initial values
        assertEquals(0L, restartedState.score, "Score should be reset")
        assertEquals(1, restartedState.level, "Level should be reset")
        assertEquals(0, restartedState.linesCleared, "Lines cleared should be reset")
        assertEquals(GameStatus.RUNNING, restartedState.status, "Status should be running")
        assertTrue(restartedState.canHold, "Should be able to hold after restart")
    }
    
    @Test
    fun testInputEventTypes() {
        val currentTime = System.currentTimeMillis()
        
        // Test key press event
        val pressEvent = InputEvent(InputIntent.Left, InputState.PRESSED, currentTime)
        assertEquals(InputIntent.Left, pressEvent.intent)
        assertEquals(InputState.PRESSED, pressEvent.state)
        assertEquals(currentTime, pressEvent.timestamp)
        
        // Test key release event
        val releaseEvent = InputEvent(InputIntent.Left, InputState.RELEASED, currentTime + 100)
        assertEquals(InputIntent.Left, releaseEvent.intent)
        assertEquals(InputState.RELEASED, releaseEvent.state)
        assertEquals(currentTime + 100, releaseEvent.timestamp)
    }
    
    @Test
    fun testArrowKeyBindings() {
        val settings = Settings.default()
        
        // Test that arrow key numeric codes work
        val leftBinding = settings.keyBindings["Left"]
        val rightBinding = settings.keyBindings["Right"]
        val upBinding = settings.keyBindings["RotateCW"]
        val downBinding = settings.keyBindings["SoftDrop"]
        
        // Test arrow key codes (37=left, 39=right, 38=up, 40=down)
        assertTrue(isKeyBound("37", leftBinding), "Left arrow key (37) should be bound")
        assertTrue(isKeyBound("39", rightBinding), "Right arrow key (39) should be bound")
        assertTrue(isKeyBound("38", upBinding), "Up arrow key (38) should be bound")
        assertTrue(isKeyBound("40", downBinding), "Down arrow key (40) should be bound")
        
        // Test that WASD keys still work as primary bindings
        assertTrue(isKeyBound("A", leftBinding), "A key should still be bound to left")
        assertTrue(isKeyBound("D", rightBinding), "D key should still be bound to right")
        assertTrue(isKeyBound("K", upBinding), "K key should still be bound to rotate CW")
        assertTrue(isKeyBound("S", downBinding), "S key should still be bound to soft drop")
    }
    
    private fun isKeyBound(keyName: String, keyBinding: KeyBinding?): Boolean {
        if (keyBinding == null) return false
        return keyName == keyBinding.primary || keyName == keyBinding.secondary
    }
}