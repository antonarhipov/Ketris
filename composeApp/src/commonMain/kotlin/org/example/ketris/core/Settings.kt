package org.example.ketris.core

import kotlinx.serialization.Serializable

/**
 * Theme options for the game UI.
 */
@Serializable
enum class Theme {
    LIGHT,
    DARK,
    AUTO // Follow system theme
}

/**
 * Color scheme for tetromino pieces and UI elements.
 */
@Serializable
data class ColorScheme(
    // Tetromino colors
    val colorI: String = "#00FFFF", // Cyan
    val colorO: String = "#FFFF00", // Yellow
    val colorT: String = "#FF00FF", // Magenta
    val colorJ: String = "#0000FF", // Blue
    val colorL: String = "#FF8000", // Orange
    val colorS: String = "#00FF00", // Green
    val colorZ: String = "#FF0000", // Red
    val colorEmpty: String = "#808080", // Gray
    
    // UI colors
    val background: String = "#000000", // Black
    val gridLines: String = "#808080", // Gray
    val text: String = "#FFFFFF", // White
    val textSecondary: String = "#CCCCCC", // Light gray
    val surface: String = "#1A1A1A", // Dark gray
    val surfaceVariant: String = "#2A2A2A" // Lighter dark gray
) {
    companion object {
        fun light(): ColorScheme = ColorScheme(
            // Brighter, more saturated colors for light theme
            colorI = "#00CCCC",
            colorO = "#CCCC00", 
            colorT = "#CC00CC",
            colorJ = "#0000CC",
            colorL = "#CC6600",
            colorS = "#00CC00",
            colorZ = "#CC0000",
            colorEmpty = "#666666",
            
            background = "#F5F5F5",
            gridLines = "#CCCCCC",
            text = "#000000",
            textSecondary = "#666666",
            surface = "#FFFFFF",
            surfaceVariant = "#F0F0F0"
        )
        
        fun dark(): ColorScheme = ColorScheme() // Uses default values which are dark
    }
}

/**
 * Represents a key binding for an input intent.
 * Uses key names as strings for cross-platform compatibility.
 */
@Serializable
data class KeyBinding(
    val primary: String,
    val secondary: String? = null
) {
    companion object {
        // Default key bindings matching current hardcoded values
        // Note: Arrow key codes in Compose are represented as numbers when converted to string
        val DEFAULT_LEFT = KeyBinding("A", "37")  // 37 is left arrow key code
        val DEFAULT_RIGHT = KeyBinding("D", "39") // 39 is right arrow key code  
        val DEFAULT_ROTATE_CW = KeyBinding("K", "38") // 38 is up arrow key code
        val DEFAULT_ROTATE_CCW = KeyBinding("J", "Z")
        val DEFAULT_SOFT_DROP = KeyBinding("S", "40") // 40 is down arrow key code
        val DEFAULT_HARD_DROP = KeyBinding("Spacebar")
        val DEFAULT_HOLD = KeyBinding("C", "16") // 16 is shift key code
        val DEFAULT_PAUSE = KeyBinding("P", "27") // 27 is escape key code
    }
}

/**
 * Complete settings configuration for the game.
 * Includes key bindings, game timing, UI preferences, and high scores.
 */
@Serializable
data class Settings(
    // Key bindings
    val keyBindings: Map<String, KeyBinding> = defaultKeyBindings(),
    
    // Game configuration
    val gameConfig: GameConfiguration = GameConfiguration(),
    
    // UI preferences
    val soundEnabled: Boolean = true,
    val showGhostPiece: Boolean = true,
    val showNextQueue: Boolean = true,
    val nextQueueSize: Int = 5,
    val theme: Theme = Theme.DARK,
    val colorScheme: ColorScheme = ColorScheme.dark(),
    
    // High scores
    val highScores: List<HighScore> = emptyList()
) {
    companion object {
        fun default(): Settings = Settings()
        
        private fun defaultKeyBindings(): Map<String, KeyBinding> = mapOf(
            "Left" to KeyBinding.DEFAULT_LEFT,
            "Right" to KeyBinding.DEFAULT_RIGHT,
            "RotateCW" to KeyBinding.DEFAULT_ROTATE_CW,
            "RotateCCW" to KeyBinding.DEFAULT_ROTATE_CCW,
            "SoftDrop" to KeyBinding.DEFAULT_SOFT_DROP,
            "HardDrop" to KeyBinding.DEFAULT_HARD_DROP,
            "Hold" to KeyBinding.DEFAULT_HOLD,
            "Pause" to KeyBinding.DEFAULT_PAUSE
        )
    }
    
    /**
     * Get the Configuration object for the game engine.
     */
    fun toConfiguration(): Configuration {
        return Configuration(
            baseGravityDelay = gameConfig.baseGravityDelay,
            lockDelay = gameConfig.lockDelay,
            lineClearDelay = gameConfig.lineClearDelay,
            dasDelay = gameConfig.dasDelay,
            arrDelay = gameConfig.arrDelay,
            softDropMultiplier = gameConfig.softDropMultiplier,
            hardDropEnabled = gameConfig.hardDropEnabled,
            linesPerLevel = gameConfig.linesPerLevel,
            maxLevel = gameConfig.maxLevel,
            holdEnabled = gameConfig.holdEnabled,
            ghostPieceEnabled = showGhostPiece,
            nextQueueSize = nextQueueSize,
            softDropPoints = gameConfig.softDropPoints,
            hardDropPoints = gameConfig.hardDropPoints
        )
    }
    
    /**
     * Update high scores with a new score, maintaining top 10.
     */
    fun addHighScore(score: Long, level: Int, linesCleared: Int): Settings {
        val newScore = HighScore(
            score = score,
            level = level,
            linesCleared = linesCleared,
            timestamp = System.currentTimeMillis()
        )
        
        val updatedScores = (highScores + newScore)
            .sortedByDescending { it.score }
            .take(10)
        
        return copy(highScores = updatedScores)
    }
}

/**
 * Game timing and mechanics configuration.
 * Separate from Settings to allow for easy presets.
 */
@Serializable
data class GameConfiguration(
    val baseGravityDelay: Long = Constants.BASE_GRAVITY_DELAY,
    val lockDelay: Long = Constants.LOCK_DELAY,
    val lineClearDelay: Long = Constants.LINE_CLEAR_DELAY,
    val dasDelay: Long = Constants.DAS_DELAY,
    val arrDelay: Long = Constants.ARR_DELAY,
    val softDropMultiplier: Int = 20,
    val hardDropEnabled: Boolean = true,
    val linesPerLevel: Int = Constants.LINES_PER_LEVEL,
    val maxLevel: Int = Constants.MAX_LEVEL,
    val holdEnabled: Boolean = true,
    val softDropPoints: Int = Constants.SOFT_DROP_POINTS,
    val hardDropPoints: Int = Constants.HARD_DROP_POINTS
) {
    companion object {
        fun default(): GameConfiguration = GameConfiguration()
        
        fun fast(): GameConfiguration = GameConfiguration(
            baseGravityDelay = 300L,
            lockDelay = 300L,
            dasDelay = 100L,
            arrDelay = 20L
        )
        
        fun relaxed(): GameConfiguration = GameConfiguration(
            baseGravityDelay = 1200L,
            lockDelay = 1000L,
            dasDelay = 200L,
            arrDelay = 50L
        )
    }
}

/**
 * High score entry.
 */
@Serializable
data class HighScore(
    val score: Long,
    val level: Int,
    val linesCleared: Int,
    val timestamp: Long
) {
    fun getFormattedDate(): String {
        // Simple date formatting - could be improved with proper date library
        return java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(java.util.Date(timestamp))
    }
}