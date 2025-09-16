package org.example.ketris.core

/**
 * Represents a point with x and y coordinates.
 */
data class Point(val x: Int, val y: Int)

/**
 * Enumeration of all Tetromino piece types.
 */
enum class TetrominoType {
    I, O, T, J, L, S, Z
}

/**
 * Represents a Tetromino piece with its shape data for all rotation states.
 * Each rotation state is defined as a list of cell offsets from the piece's center.
 */
data class Tetromino(
    val type: TetrominoType,
    val rotations: List<List<Point>>
) {
    companion object {
        /**
         * All Tetromino definitions with their 4 rotation states.
         * Rotation states: 0 = spawn state, 1 = 90° CW, 2 = 180°, 3 = 270° CW
         */
        val ALL_PIECES = mapOf(
            TetrominoType.I to Tetromino(
                type = TetrominoType.I,
                rotations = listOf(
                    // State 0: Horizontal
                    listOf(Point(-1, 0), Point(0, 0), Point(1, 0), Point(2, 0)),
                    // State 1: Vertical
                    listOf(Point(0, -1), Point(0, 0), Point(0, 1), Point(0, 2)),
                    // State 2: Horizontal (same as 0)
                    listOf(Point(-1, 0), Point(0, 0), Point(1, 0), Point(2, 0)),
                    // State 3: Vertical (same as 1)
                    listOf(Point(0, -1), Point(0, 0), Point(0, 1), Point(0, 2))
                )
            ),
            
            TetrominoType.O to Tetromino(
                type = TetrominoType.O,
                rotations = listOf(
                    // All states are the same for O piece
                    listOf(Point(0, 0), Point(1, 0), Point(0, 1), Point(1, 1)),
                    listOf(Point(0, 0), Point(1, 0), Point(0, 1), Point(1, 1)),
                    listOf(Point(0, 0), Point(1, 0), Point(0, 1), Point(1, 1)),
                    listOf(Point(0, 0), Point(1, 0), Point(0, 1), Point(1, 1))
                )
            ),
            
            TetrominoType.T to Tetromino(
                type = TetrominoType.T,
                rotations = listOf(
                    // State 0: T pointing up
                    listOf(Point(-1, 0), Point(0, 0), Point(1, 0), Point(0, -1)),
                    // State 1: T pointing right
                    listOf(Point(0, -1), Point(0, 0), Point(0, 1), Point(1, 0)),
                    // State 2: T pointing down
                    listOf(Point(-1, 0), Point(0, 0), Point(1, 0), Point(0, 1)),
                    // State 3: T pointing left
                    listOf(Point(0, -1), Point(0, 0), Point(0, 1), Point(-1, 0))
                )
            ),
            
            TetrominoType.J to Tetromino(
                type = TetrominoType.J,
                rotations = listOf(
                    // State 0: J normal
                    listOf(Point(-1, -1), Point(-1, 0), Point(0, 0), Point(1, 0)),
                    // State 1: J rotated 90° CW
                    listOf(Point(0, -1), Point(1, -1), Point(0, 0), Point(0, 1)),
                    // State 2: J rotated 180°
                    listOf(Point(-1, 0), Point(0, 0), Point(1, 0), Point(1, 1)),
                    // State 3: J rotated 270° CW
                    listOf(Point(0, -1), Point(0, 0), Point(0, 1), Point(-1, 1))
                )
            ),
            
            TetrominoType.L to Tetromino(
                type = TetrominoType.L,
                rotations = listOf(
                    // State 0: L normal
                    listOf(Point(-1, 0), Point(0, 0), Point(1, 0), Point(1, -1)),
                    // State 1: L rotated 90° CW
                    listOf(Point(0, -1), Point(0, 0), Point(0, 1), Point(1, 1)),
                    // State 2: L rotated 180°
                    listOf(Point(-1, 1), Point(-1, 0), Point(0, 0), Point(1, 0)),
                    // State 3: L rotated 270° CW
                    listOf(Point(-1, -1), Point(0, -1), Point(0, 0), Point(0, 1))
                )
            ),
            
            TetrominoType.S to Tetromino(
                type = TetrominoType.S,
                rotations = listOf(
                    // State 0: S horizontal
                    listOf(Point(-1, 0), Point(0, 0), Point(0, -1), Point(1, -1)),
                    // State 1: S vertical
                    listOf(Point(0, -1), Point(0, 0), Point(1, 0), Point(1, 1)),
                    // State 2: S horizontal (same as 0)
                    listOf(Point(-1, 0), Point(0, 0), Point(0, -1), Point(1, -1)),
                    // State 3: S vertical (same as 1)
                    listOf(Point(0, -1), Point(0, 0), Point(1, 0), Point(1, 1))
                )
            ),
            
            TetrominoType.Z to Tetromino(
                type = TetrominoType.Z,
                rotations = listOf(
                    // State 0: Z horizontal
                    listOf(Point(-1, -1), Point(0, -1), Point(0, 0), Point(1, 0)),
                    // State 1: Z vertical
                    listOf(Point(1, -1), Point(1, 0), Point(0, 0), Point(0, 1)),
                    // State 2: Z horizontal (same as 0)
                    listOf(Point(-1, -1), Point(0, -1), Point(0, 0), Point(1, 0)),
                    // State 3: Z vertical (same as 1)
                    listOf(Point(1, -1), Point(1, 0), Point(0, 0), Point(0, 1))
                )
            )
        )
        
        /**
         * Get a Tetromino by its type.
         */
        fun getPiece(type: TetrominoType): Tetromino {
            return ALL_PIECES[type] ?: throw IllegalArgumentException("Unknown piece type: $type")
        }
        
        /**
         * Get the shape (list of points) for a specific piece type and rotation state.
         */
        fun getShape(type: TetrominoType, rotation: Int): List<Point> {
            val piece = getPiece(type)
            return piece.rotations[rotation % 4]
        }
    }
}