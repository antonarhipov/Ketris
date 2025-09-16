package org.example.ketris.core

/**
 * Core constants for the Ketris (Tetris) game.
 */
object Constants {
    // Board dimensions
    const val BOARD_WIDTH = 10
    const val BOARD_HEIGHT = 20
    const val BOARD_HIDDEN_ROWS = 4  // Hidden rows above visible area for spawning
    const val BOARD_TOTAL_HEIGHT = BOARD_HEIGHT + BOARD_HIDDEN_ROWS
    
    // Spawn position for new pieces (center-top of visible area)
    const val SPAWN_X = BOARD_WIDTH / 2 - 1  // Adjusted for piece center
    const val SPAWN_Y = BOARD_HIDDEN_ROWS - 1  // Just above visible area
    
    // Game timing constants (in milliseconds)
    const val BASE_GRAVITY_DELAY = 1300L  // Level 1 gravity delay (slightly slower for easier play)
    const val LOCK_DELAY = 500L  // Time before piece locks after landing
    const val LINE_CLEAR_DELAY = 300L  // Animation delay for line clearing
    
    // Input timing constants
    const val DAS_DELAY = 167L  // Delayed Auto Shift initial delay
    const val ARR_DELAY = 33L   // Auto Repeat Rate delay between repeats
    
    // Scoring constants
    const val SOFT_DROP_POINTS = 1
    const val HARD_DROP_POINTS = 2
    
    // Line clear scoring (base values, multiplied by level)
    const val SINGLE_LINE_SCORE = 100
    const val DOUBLE_LINE_SCORE = 300
    const val TRIPLE_LINE_SCORE = 500
    const val TETRIS_SCORE = 800
    
    // Level progression
    const val LINES_PER_LEVEL = 10
    const val MAX_LEVEL = 20
}