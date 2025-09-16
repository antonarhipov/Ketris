package org.example.ketris.core

/**
 * Manages input state and timing for DAS (Delayed Auto Shift) and ARR (Auto Repeat Rate).
 * Handles debouncing and simultaneous key handling rules.
 */
class InputManager(
    private val configuration: Configuration = Configuration.default()
) {
    // Track which inputs are currently held down
    private val heldInputs = mutableMapOf<InputIntent, Long>()
    
    // Track when each input last fired (for ARR timing)
    private val lastFireTime = mutableMapOf<InputIntent, Long>()
    
    // Track inputs that should repeat (movement and soft drop)
    private val repeatableInputs = setOf(
        InputIntent.Left,
        InputIntent.Right,
        InputIntent.SoftDrop
    )
    
    // Track inputs that are one-shot (rotation, hard drop, hold, pause)
    private val oneShotInputs = setOf(
        InputIntent.RotateCW,
        InputIntent.RotateCCW,
        InputIntent.Rotate180,
        InputIntent.HardDrop,
        InputIntent.Hold,
        InputIntent.Pause
    )
    
    /**
     * Process an input event and return the intents that should be executed.
     */
    fun processInput(event: InputEvent): List<InputIntent> {
        val currentTime = event.timestamp
        val intent = event.intent
        
        return when (event.state) {
            InputState.PRESSED -> handlePress(intent, currentTime)
            InputState.RELEASED -> handleRelease(intent, currentTime)
        }
    }
    
    /**
     * Update timing and return intents that should fire due to repeat timing.
     * Should be called regularly (e.g., every frame) to handle DAS/ARR.
     */
    fun update(currentTime: Long): List<InputIntent> {
        val intentsToFire = mutableListOf<InputIntent>()
        
        for ((intent, pressTime) in heldInputs) {
            if (intent in repeatableInputs) {
                val timeSincePress = currentTime - pressTime
                val lastFire = lastFireTime[intent] ?: pressTime
                val timeSinceLastFire = currentTime - lastFire
                
                // Check if we should fire due to DAS (initial delay) or ARR (repeat rate)
                val shouldFire = if (lastFire == pressTime) {
                    // First repeat - check DAS delay
                    timeSincePress >= configuration.dasDelay
                } else {
                    // Subsequent repeats - check ARR delay
                    timeSinceLastFire >= configuration.arrDelay
                }
                
                if (shouldFire) {
                    intentsToFire.add(intent)
                    lastFireTime[intent] = currentTime
                }
            }
        }
        
        return intentsToFire
    }
    
    private fun handlePress(intent: InputIntent, currentTime: Long): List<InputIntent> {
        val intentsToFire = mutableListOf<InputIntent>()
        
        // Handle simultaneous key conflicts
        when (intent) {
            InputIntent.Left -> {
                // Cancel right movement if both are pressed
                if (heldInputs.containsKey(InputIntent.Right)) {
                    heldInputs.remove(InputIntent.Right)
                    lastFireTime.remove(InputIntent.Right)
                }
                heldInputs[intent] = currentTime
                intentsToFire.add(intent) // Fire immediately on press
            }
            
            InputIntent.Right -> {
                // Cancel left movement if both are pressed
                if (heldInputs.containsKey(InputIntent.Left)) {
                    heldInputs.remove(InputIntent.Left)
                    lastFireTime.remove(InputIntent.Left)
                }
                heldInputs[intent] = currentTime
                intentsToFire.add(intent) // Fire immediately on press
            }
            
            InputIntent.SoftDrop -> {
                heldInputs[intent] = currentTime
                intentsToFire.add(intent) // Fire immediately on press
            }
            
            InputIntent.RotateCW,
            InputIntent.RotateCCW,
            InputIntent.Rotate180,
            InputIntent.HardDrop,
            InputIntent.Hold,
            InputIntent.Pause -> {
                // One-shot inputs fire immediately and don't repeat
                if (!heldInputs.containsKey(intent)) {
                    intentsToFire.add(intent)
                    heldInputs[intent] = currentTime // Track to prevent repeat until release
                }
            }
        }
        
        return intentsToFire
    }
    
    private fun handleRelease(intent: InputIntent, currentTime: Long): List<InputIntent> {
        heldInputs.remove(intent)
        lastFireTime.remove(intent)
        return emptyList() // No intents fire on release
    }
    
    /**
     * Check if an input is currently held down.
     */
    fun isHeld(intent: InputIntent): Boolean = heldInputs.containsKey(intent)
    
    /**
     * Clear all held inputs (useful for pause/unpause or game state changes).
     */
    fun clearAll() {
        heldInputs.clear()
        lastFireTime.clear()
    }
    
    /**
     * Get debug information about current input state.
     */
    fun getDebugInfo(): String {
        return buildString {
            appendLine("Held inputs: ${heldInputs.keys}")
            appendLine("DAS delay: ${configuration.dasDelay}ms")
            appendLine("ARR delay: ${configuration.arrDelay}ms")
        }
    }
}