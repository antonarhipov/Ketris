package org.example.ketris.core

/**
 * Sealed class representing all possible actions that can modify the game state.
 * This follows the MVI/Redux pattern where all state changes are represented as actions.
 */
sealed class GameAction {
    
    // Input-driven actions
    data object MoveLeft : GameAction()
    data object MoveRight : GameAction()
    data object RotateClockwise : GameAction()
    data object RotateCounterClockwise : GameAction()
    data object Rotate180 : GameAction()
    data object SoftDrop : GameAction()
    data object HardDrop : GameAction()
    data object Hold : GameAction()
    
    // Game state actions
    data object Pause : GameAction()
    data object Resume : GameAction()
    data object Restart : GameAction()
    
    // Time-driven actions
    data object ApplyGravity : GameAction()
    data object LockPiece : GameAction()
    
    // Internal game actions
    data class ProcessLineClear(val clearedLines: List<Int>) : GameAction()
    data class SpawnNextPiece(val pieceType: TetrominoType) : GameAction()
    data object CheckGameOver : GameAction()
    
    // System actions
    data class UpdateScore(val points: Int) : GameAction()
    data class UpdateLevel(val newLevel: Int) : GameAction()
    data class UpdateCombo(val newCombo: Int) : GameAction()
    data class UpdateBackToBack(val isBackToBack: Boolean) : GameAction()
}