package org.example.ketris.core

/**
 * Represents a single cell on the game board.
 * Can be empty or contain a piece of a specific type.
 */
data class Cell(
    val type: TetrominoType? = null,
    val isEmpty: Boolean = type == null
) {
    companion object {
        val EMPTY = Cell()
        
        fun filled(type: TetrominoType) = Cell(type = type, isEmpty = false)
    }
}

/**
 * Represents the game grid/board with cells.
 */
data class Grid(
    val width: Int,
    val height: Int,
    val cells: List<List<Cell>>
) {
    init {
        require(cells.size == height) { "Grid height mismatch: expected $height, got ${cells.size}" }
        require(cells.all { it.size == width }) { "Grid width mismatch: expected $width" }
    }
    
    /**
     * Get cell at specific coordinates. Returns null if out of bounds.
     */
    fun getCell(x: Int, y: Int): Cell? {
        return if (x in 0 until width && y in 0 until height) {
            cells[y][x]
        } else null
    }
    
    /**
     * Check if coordinates are within bounds.
     */
    fun isInBounds(x: Int, y: Int): Boolean {
        return x in 0 until width && y in 0 until height
    }
    
    /**
     * Check if a cell is empty at given coordinates.
     */
    fun isEmpty(x: Int, y: Int): Boolean {
        return getCell(x, y)?.isEmpty ?: false
    }
    
    /**
     * Set a cell at specific coordinates, returning a new Grid.
     */
    fun setCell(x: Int, y: Int, cell: Cell): Grid {
        if (!isInBounds(x, y)) return this
        
        val newCells = cells.mapIndexed { rowIndex, row ->
            if (rowIndex == y) {
                row.mapIndexed { colIndex, existingCell ->
                    if (colIndex == x) cell else existingCell
                }
            } else row
        }
        
        return copy(cells = newCells)
    }
    
    companion object {
        /**
         * Create an empty grid with specified dimensions.
         */
        fun empty(width: Int, height: Int): Grid {
            val cells = (0 until height).map { 
                (0 until width).map { Cell.EMPTY }
            }
            return Grid(width, height, cells)
        }
        
        /**
         * Create a standard Tetris board (10x24 with 4 hidden rows at top).
         */
        fun standard(): Grid {
            return empty(Constants.BOARD_WIDTH, Constants.BOARD_TOTAL_HEIGHT)
        }
    }
}

/**
 * Represents an active (falling) piece on the board.
 */
data class ActivePiece(
    val type: TetrominoType,
    val rotation: Int,
    val position: Point
) {
    /**
     * Get the current shape (list of cell positions) of this piece.
     */
    fun getShape(): List<Point> {
        return Tetromino.getShape(type, rotation)
    }
    
    /**
     * Get the absolute positions of all cells occupied by this piece.
     */
    fun getAbsolutePositions(): List<Point> {
        return getShape().map { offset ->
            Point(position.x + offset.x, position.y + offset.y)
        }
    }
    
    /**
     * Create a new piece with updated position.
     */
    fun withPosition(newPosition: Point): ActivePiece {
        return copy(position = newPosition)
    }
    
    /**
     * Create a new piece with updated rotation.
     */
    fun withRotation(newRotation: Int): ActivePiece {
        return copy(rotation = newRotation % 4)
    }
    
    /**
     * Move the piece by the given offset.
     */
    fun move(dx: Int, dy: Int): ActivePiece {
        return withPosition(Point(position.x + dx, position.y + dy))
    }
    
    /**
     * Rotate the piece clockwise.
     */
    fun rotateCW(): ActivePiece {
        return withRotation(rotation + 1)
    }
    
    /**
     * Rotate the piece counter-clockwise.
     */
    fun rotateCCW(): ActivePiece {
        return withRotation(rotation - 1)
    }
    
    companion object {
        /**
         * Create a new piece at the spawn position.
         */
        fun spawn(type: TetrominoType): ActivePiece {
            return ActivePiece(
                type = type,
                rotation = 0,
                position = Point(Constants.SPAWN_X, Constants.SPAWN_Y)
            )
        }
    }
}

/**
 * Represents the current game status.
 */
enum class GameStatus {
    RUNNING,
    PAUSED,
    GAME_OVER
}

/**
 * Animation state for line clear effects.
 */
data class LineClearAnimation(
    val clearedLines: List<Int>, // Y coordinates of cleared lines
    val startTime: Long, // When the animation started
    val duration: Long = 500L // Animation duration in milliseconds
) {
    fun isActive(currentTime: Long): Boolean = currentTime - startTime < duration
    fun getProgress(currentTime: Long): Float = 
        ((currentTime - startTime).toFloat() / duration).coerceIn(0f, 1f)
}

/**
 * Animation state for level up effects.
 */
data class LevelUpAnimation(
    val newLevel: Int,
    val startTime: Long,
    val duration: Long = 1000L // Animation duration in milliseconds
) {
    fun isActive(currentTime: Long): Boolean = currentTime - startTime < duration
    fun getProgress(currentTime: Long): Float = 
        ((currentTime - startTime).toFloat() / duration).coerceIn(0f, 1f)
}

/**
 * Complete game state containing all information needed to represent the current game.
 */
data class GameState(
    val grid: Grid,
    val activePiece: ActivePiece?,
    val holdPiece: TetrominoType?,
    val nextQueue: List<TetrominoType>,
    val canHold: Boolean,
    val score: Long,
    val level: Int,
    val linesCleared: Int,
    val combo: Int,
    val backToBack: Boolean, // b2b - for T-spins and Tetrises
    val status: GameStatus,
    val pieceGenerator: PieceGenerator,
    
    // Animation states
    val lineClearAnimation: LineClearAnimation? = null,
    val levelUpAnimation: LevelUpAnimation? = null
) {
    /**
     * Check if the game is currently playable (running and has an active piece).
     */
    val isPlayable: Boolean
        get() = status == GameStatus.RUNNING && activePiece != null
    
    /**
     * Get the current gravity delay based on level.
     */
    fun getGravityDelay(): Long {
        // Simple gravity curve: faster at higher levels
        val levelMultiplier = maxOf(1, 21 - level) // Level 1 = 20x, Level 20 = 1x
        return Constants.BASE_GRAVITY_DELAY / levelMultiplier
    }
    
    companion object {
        /**
         * Create initial game state for a new game.
         */
        fun initial(pieceGenerator: PieceGenerator = PieceGenerator()): GameState {
            val firstPiece = pieceGenerator.nextPiece()
            val nextQueue = pieceGenerator.peekNext(5)
            
            return GameState(
                grid = Grid.standard(),
                activePiece = ActivePiece.spawn(firstPiece),
                holdPiece = null,
                nextQueue = nextQueue,
                canHold = true,
                score = 0L,
                level = 1,
                linesCleared = 0,
                combo = 0,
                backToBack = false,
                status = GameStatus.RUNNING,
                pieceGenerator = pieceGenerator
            )
        }
    }
}

/**
 * Configuration settings for game behavior and timing.
 */
data class Configuration(
    // Gravity and timing
    val baseGravityDelay: Long = Constants.BASE_GRAVITY_DELAY,
    val lockDelay: Long = Constants.LOCK_DELAY,
    val lineClearDelay: Long = Constants.LINE_CLEAR_DELAY,
    
    // Input timing (DAS/ARR)
    val dasDelay: Long = Constants.DAS_DELAY,
    val arrDelay: Long = Constants.ARR_DELAY,
    
    // Drop speeds
    val softDropMultiplier: Int = 20, // How much faster soft drop is
    val hardDropEnabled: Boolean = true,
    
    // Level progression
    val linesPerLevel: Int = Constants.LINES_PER_LEVEL,
    val maxLevel: Int = Constants.MAX_LEVEL,
    
    // Gameplay features
    val holdEnabled: Boolean = true,
    val ghostPieceEnabled: Boolean = true,
    val nextQueueSize: Int = 5,
    
    // Scoring multipliers
    val softDropPoints: Int = Constants.SOFT_DROP_POINTS,
    val hardDropPoints: Int = Constants.HARD_DROP_POINTS
) {
    /**
     * Calculate gravity delay for a specific level.
     */
    fun getGravityDelay(level: Int): Long {
        val levelMultiplier = maxOf(1, 21 - level)
        return baseGravityDelay / levelMultiplier
    }
    
    /**
     * Calculate soft drop delay.
     */
    fun getSoftDropDelay(level: Int): Long {
        return getGravityDelay(level) / softDropMultiplier
    }
    
    companion object {
        /**
         * Default configuration with standard Tetris settings.
         */
        fun default(): Configuration = Configuration()
        
        /**
         * Configuration for faster gameplay.
         */
        fun fast(): Configuration = Configuration(
            dasDelay = 100L,
            arrDelay = 16L,
            softDropMultiplier = 30
        )
        
        /**
         * Configuration for slower, more relaxed gameplay.
         */
        fun relaxed(): Configuration = Configuration(
            baseGravityDelay = 2000L,
            lockDelay = 1000L,
            dasDelay = 250L,
            arrDelay = 50L
        )
    }
}