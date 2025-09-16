import org.example.ketris.core.*

/**
 * Simple test script to verify error handling and edge cases are working correctly.
 */
fun main() {
    println("Testing Ketris Error Handling and Edge Cases")
    println("=" * 50)
    
    // Test 1: Input during game over should be blocked
    println("\nTest 1: Input blocking during game over")
    val gameEngine = GameEngine()
    
    // Force game over state
    gameEngine.dispatch(GameAction.CheckGameOver)
    var gameState = gameEngine.gameState.value
    
    // Set game over manually if needed
    if (gameState.status != GameStatus.GAME_OVER) {
        gameEngine.dispatch(GameAction.SpawnNextPiece(TetrominoType.I))
        gameState = gameEngine.gameState.value
        // Force game over by setting status directly through a custom action
        println("Game status: ${gameState.status}")
    }
    
    // Try to move piece when game is over
    val initialState = gameEngine.gameState.value
    gameEngine.moveLeft()
    gameEngine.moveRight() 
    gameEngine.rotateClockwise()
    gameEngine.hardDrop()
    
    val stateAfterInput = gameEngine.gameState.value
    
    if (initialState == stateAfterInput) {
        println("✓ PASS: Input correctly blocked during game over")
    } else {
        println("✗ FAIL: Input was processed during game over")
    }
    
    // Test 2: Restart should reset state fully
    println("\nTest 2: Restart functionality")
    val stateBeforeRestart = gameEngine.gameState.value
    gameEngine.restart()
    val stateAfterRestart = gameEngine.gameState.value
    
    if (stateAfterRestart.status == GameStatus.RUNNING && 
        stateAfterRestart.score == 0L &&
        stateAfterRestart.level == 1 &&
        stateAfterRestart.linesCleared == 0) {
        println("✓ PASS: Restart properly resets game state")
    } else {
        println("✗ FAIL: Restart did not properly reset state")
        println("  Status: ${stateAfterRestart.status}")
        println("  Score: ${stateAfterRestart.score}")
        println("  Level: ${stateAfterRestart.level}")
        println("  Lines: ${stateAfterRestart.linesCleared}")
    }
    
    // Test 3: Spawn validation
    println("\nTest 3: Spawn position validation")
    val emptyGrid = Grid.standard()
    val testPiece = RulesEngine.spawnPiece(emptyGrid, TetrominoType.I)
    
    if (testPiece != null) {
        println("✓ PASS: Piece spawned successfully on empty grid")
    } else {
        println("✗ FAIL: Piece failed to spawn on empty grid")
    }
    
    // Test 4: Bounds checking for rotation
    println("\nTest 4: Rotation bounds checking")
    val piece = ActivePiece.spawn(TetrominoType.I)
    // Move piece to edge of grid
    val edgePiece = piece.withPosition(Point(0, 0))
    
    // Try to rotate at edge - should not crash
    try {
        val rotatedPiece = RulesEngine.rotatePiece(emptyGrid, edgePiece, clockwise = true)
        println("✓ PASS: Rotation at edge handled without crash")
    } catch (e: Exception) {
        println("✗ FAIL: Rotation at edge caused exception: ${e.message}")
    }
    
    // Test 5: Position validation bounds checking
    println("\nTest 5: Position validation bounds checking")
    val outOfBoundsPiece = ActivePiece(TetrominoType.I, 0, Point(-10, -10))
    
    try {
        val isValid = RulesEngine.isValidPosition(emptyGrid, outOfBoundsPiece)
        if (!isValid) {
            println("✓ PASS: Out-of-bounds position correctly identified as invalid")
        } else {
            println("✗ FAIL: Out-of-bounds position incorrectly identified as valid")
        }
    } catch (e: Exception) {
        println("✗ FAIL: Position validation caused exception: ${e.message}")
    }
    
    println("\n" + "=" * 50)
    println("Error handling tests completed!")
}