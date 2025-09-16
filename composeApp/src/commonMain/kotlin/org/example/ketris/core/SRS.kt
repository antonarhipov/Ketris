package org.example.ketris.core

/**
 * Super Rotation System (SRS) implementation for Tetris.
 * Defines wall-kick tables for proper piece rotation behavior.
 */
object SRS {
    
    /**
     * Wall-kick data for JLSTZ pieces (standard pieces except I and O).
     * Each entry represents the offset tests to try when rotating from one state to another.
     * Format: Map<(fromState, toState), List<Point>>
     */
    val JLSTZ_WALL_KICKS = mapOf(
        // 0->1 (spawn to 90° CW)
        (0 to 1) to listOf(
            Point(0, 0),   // No offset (basic rotation)
            Point(-1, 0),  // Move left
            Point(-1, 1),  // Move left and up
            Point(0, -2),  // Move down 2
            Point(-1, -2)  // Move left and down 2
        ),
        
        // 1->0 (90° CW to spawn)
        (1 to 0) to listOf(
            Point(0, 0),   // No offset
            Point(1, 0),   // Move right
            Point(1, -1),  // Move right and down
            Point(0, 2),   // Move up 2
            Point(1, 2)    // Move right and up 2
        ),
        
        // 1->2 (90° CW to 180°)
        (1 to 2) to listOf(
            Point(0, 0),   // No offset
            Point(1, 0),   // Move right
            Point(1, -1),  // Move right and down
            Point(0, 2),   // Move up 2
            Point(1, 2)    // Move right and up 2
        ),
        
        // 2->1 (180° to 90° CW)
        (2 to 1) to listOf(
            Point(0, 0),   // No offset
            Point(-1, 0),  // Move left
            Point(-1, 1),  // Move left and up
            Point(0, -2),  // Move down 2
            Point(-1, -2)  // Move left and down 2
        ),
        
        // 2->3 (180° to 270° CW)
        (2 to 3) to listOf(
            Point(0, 0),   // No offset
            Point(1, 0),   // Move right
            Point(1, 1),   // Move right and up
            Point(0, -2),  // Move down 2
            Point(1, -2)   // Move right and down 2
        ),
        
        // 3->2 (270° CW to 180°)
        (3 to 2) to listOf(
            Point(0, 0),   // No offset
            Point(-1, 0),  // Move left
            Point(-1, -1), // Move left and down
            Point(0, 2),   // Move up 2
            Point(-1, 2)   // Move left and up 2
        ),
        
        // 3->0 (270° CW to spawn)
        (3 to 0) to listOf(
            Point(0, 0),   // No offset
            Point(-1, 0),  // Move left
            Point(-1, -1), // Move left and down
            Point(0, 2),   // Move up 2
            Point(-1, 2)   // Move left and up 2
        ),
        
        // 0->3 (spawn to 270° CW)
        (0 to 3) to listOf(
            Point(0, 0),   // No offset
            Point(1, 0),   // Move right
            Point(1, 1),   // Move right and up
            Point(0, -2),  // Move down 2
            Point(1, -2)   // Move right and down 2
        )
    )
    
    /**
     * Wall-kick data for I piece (special case due to its size).
     */
    val I_WALL_KICKS = mapOf(
        // 0->1 (horizontal to vertical)
        (0 to 1) to listOf(
            Point(0, 0),   // No offset
            Point(-2, 0),  // Move left 2
            Point(1, 0),   // Move right 1
            Point(-2, -1), // Move left 2 and down 1
            Point(1, 2)    // Move right 1 and up 2
        ),
        
        // 1->0 (vertical to horizontal)
        (1 to 0) to listOf(
            Point(0, 0),   // No offset
            Point(2, 0),   // Move right 2
            Point(-1, 0),  // Move left 1
            Point(2, 1),   // Move right 2 and up 1
            Point(-1, -2)  // Move left 1 and down 2
        ),
        
        // 1->2 (vertical to horizontal, flipped)
        (1 to 2) to listOf(
            Point(0, 0),   // No offset
            Point(-1, 0),  // Move left 1
            Point(2, 0),   // Move right 2
            Point(-1, 2),  // Move left 1 and up 2
            Point(2, -1)   // Move right 2 and down 1
        ),
        
        // 2->1 (horizontal flipped to vertical)
        (2 to 1) to listOf(
            Point(0, 0),   // No offset
            Point(1, 0),   // Move right 1
            Point(-2, 0),  // Move left 2
            Point(1, -2),  // Move right 1 and down 2
            Point(-2, 1)   // Move left 2 and up 1
        ),
        
        // 2->3 (horizontal flipped to vertical flipped)
        (2 to 3) to listOf(
            Point(0, 0),   // No offset
            Point(2, 0),   // Move right 2
            Point(-1, 0),  // Move left 1
            Point(2, 1),   // Move right 2 and up 1
            Point(-1, -2)  // Move left 1 and down 2
        ),
        
        // 3->2 (vertical flipped to horizontal flipped)
        (3 to 2) to listOf(
            Point(0, 0),   // No offset
            Point(-2, 0),  // Move left 2
            Point(1, 0),   // Move right 1
            Point(-2, -1), // Move left 2 and down 1
            Point(1, 2)    // Move right 1 and up 2
        ),
        
        // 3->0 (vertical flipped to horizontal)
        (3 to 0) to listOf(
            Point(0, 0),   // No offset
            Point(1, 0),   // Move right 1
            Point(-2, 0),  // Move left 2
            Point(1, -2),  // Move right 1 and down 2
            Point(-2, 1)   // Move left 2 and up 1
        ),
        
        // 0->3 (horizontal to vertical flipped)
        (0 to 3) to listOf(
            Point(0, 0),   // No offset
            Point(-1, 0),  // Move left 1
            Point(2, 0),   // Move right 2
            Point(-1, 2),  // Move left 1 and up 2
            Point(2, -1)   // Move right 2 and down 1
        )
    )
    
    /**
     * Get wall-kick offsets for a piece rotation.
     * 
     * @param pieceType The type of piece being rotated
     * @param fromRotation Current rotation state (0-3)
     * @param toRotation Target rotation state (0-3)
     * @return List of offset points to try, in order of preference
     */
    fun getWallKicks(pieceType: TetrominoType, fromRotation: Int, toRotation: Int): List<Point> {
        // O piece doesn't rotate, so no wall kicks needed
        if (pieceType == TetrominoType.O) {
            return listOf(Point(0, 0))
        }
        
        val normalizedFrom = fromRotation % 4
        val normalizedTo = toRotation % 4
        val key = normalizedFrom to normalizedTo
        
        return when (pieceType) {
            TetrominoType.I -> I_WALL_KICKS[key] ?: listOf(Point(0, 0))
            else -> JLSTZ_WALL_KICKS[key] ?: listOf(Point(0, 0))
        }
    }
    
    /**
     * Calculate the next rotation state when rotating clockwise.
     */
    fun rotateClockwise(currentRotation: Int): Int = (currentRotation + 1) % 4
    
    /**
     * Calculate the next rotation state when rotating counter-clockwise.
     */
    fun rotateCounterClockwise(currentRotation: Int): Int = (currentRotation + 3) % 4
    
    /**
     * Calculate the rotation state when rotating 180 degrees.
     */
    fun rotate180(currentRotation: Int): Int = (currentRotation + 2) % 4
}