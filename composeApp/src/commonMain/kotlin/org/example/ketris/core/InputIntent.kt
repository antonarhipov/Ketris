package org.example.ketris.core

/**
 * Represents all possible input intents/actions in the game.
 * These are platform-agnostic input commands that can be triggered
 * by keyboard, touch, or other input methods.
 */
sealed class InputIntent {
    // Movement intents
    object Left : InputIntent()
    object Right : InputIntent()
    
    // Rotation intents
    object RotateCW : InputIntent()      // Clockwise rotation
    object RotateCCW : InputIntent()     // Counter-clockwise rotation
    object Rotate180 : InputIntent()     // 180-degree rotation (optional)
    
    // Drop intents
    object SoftDrop : InputIntent()      // Accelerated downward movement
    object HardDrop : InputIntent()      // Instant drop to bottom
    
    // Special actions
    object Hold : InputIntent()          // Hold current piece
    object Pause : InputIntent()         // Pause/unpause game
    
    override fun toString(): String = this::class.simpleName ?: "Unknown"
}

/**
 * Represents the state of an input (pressed or released).
 */
enum class InputState {
    PRESSED,
    RELEASED
}

/**
 * Represents an input event with its intent and state.
 */
data class InputEvent(
    val intent: InputIntent,
    val state: InputState,
    val timestamp: Long = System.currentTimeMillis()
)