import org.example.ketris.core.*

fun main() {
    println("Testing GameState implementation...")
    
    // Test Cell creation
    println("\n1. Testing Cell:")
    val emptyCell = Cell.EMPTY
    val filledCell = Cell.filled(TetrominoType.T)
    println("Empty cell: isEmpty=${emptyCell.isEmpty}, type=${emptyCell.type}")
    println("Filled cell: isEmpty=${filledCell.isEmpty}, type=${filledCell.type}")
    
    // Test Grid creation
    println("\n2. Testing Grid:")
    val grid = Grid.standard()
    println("Standard grid: ${grid.width}x${grid.height}")
    println("Cell at (0,0): ${grid.getCell(0, 0)}")
    println("Is (5,10) in bounds: ${grid.isInBounds(5, 10)}")
    println("Is (15,10) in bounds: ${grid.isInBounds(15, 10)}")
    
    // Test ActivePiece
    println("\n3. Testing ActivePiece:")
    val piece = ActivePiece.spawn(TetrominoType.T)
    println("Spawned T piece at: ${piece.position}")
    println("Shape points: ${piece.getShape()}")
    println("Absolute positions: ${piece.getAbsolutePositions()}")
    
    val movedPiece = piece.move(1, 2)
    println("After moving (1,2): ${movedPiece.position}")
    
    val rotatedPiece = piece.rotateCW()
    println("After rotating CW: rotation=${rotatedPiece.rotation}")
    
    // Test GameState
    println("\n4. Testing GameState:")
    val gameState = GameState.initial()
    println("Initial game state:")
    println("  Status: ${gameState.status}")
    println("  Level: ${gameState.level}")
    println("  Score: ${gameState.score}")
    println("  Active piece: ${gameState.activePiece?.type}")
    println("  Next queue size: ${gameState.nextQueue.size}")
    println("  Can hold: ${gameState.canHold}")
    println("  Is playable: ${gameState.isPlayable}")
    println("  Gravity delay: ${gameState.getGravityDelay()}ms")
    
    // Test Configuration
    println("\n5. Testing Configuration:")
    val config = Configuration.default()
    println("Default config:")
    println("  Base gravity delay: ${config.baseGravityDelay}ms")
    println("  DAS delay: ${config.dasDelay}ms")
    println("  ARR delay: ${config.arrDelay}ms")
    println("  Gravity at level 1: ${config.getGravityDelay(1)}ms")
    println("  Gravity at level 10: ${config.getGravityDelay(10)}ms")
    println("  Soft drop at level 1: ${config.getSoftDropDelay(1)}ms")
    
    val fastConfig = Configuration.fast()
    println("Fast config DAS: ${fastConfig.dasDelay}ms")
    
    println("\n✅ All tests completed successfully!")
}