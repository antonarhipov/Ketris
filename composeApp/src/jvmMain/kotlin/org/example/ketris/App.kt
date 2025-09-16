package org.example.ketris

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.example.ketris.core.*
import kotlin.system.exitProcess

enum class AppScreen {
    START,
    GAME,
    SETTINGS
}

@Composable
@Preview
fun App() {
    MaterialTheme {
        var currentScreen by remember { mutableStateOf(AppScreen.START) }
        var gameEngine by remember { mutableStateOf<GameEngine?>(null) }
        val settingsManager = remember { SettingsManager() }
        var settings by remember { mutableStateOf(settingsManager.loadSettings()) }
        
        Box(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize()
        ) {
            when (currentScreen) {
                AppScreen.START -> StartScreen(
                    onPlayClicked = {
                        gameEngine = GameEngine(configuration = settings.toConfiguration())
                        currentScreen = AppScreen.GAME
                    },
                    onSettingsClicked = {
                        currentScreen = AppScreen.SETTINGS
                    },
                    onExitClicked = {
                        exitProcess(0)
                    }
                )
                AppScreen.GAME -> gameEngine?.let { engine ->
                    GameScreen(
                        gameEngine = engine,
                        settings = settings,
                        onHighScore = { score, level, linesCleared ->
                            val updatedSettings = settings.addHighScore(score, level, linesCleared)
                            settings = updatedSettings
                            settingsManager.saveSettings(updatedSettings)
                        },
                        onBackToMenu = {
                            engine.stop()
                            gameEngine = null
                            currentScreen = AppScreen.START
                        }
                    )
                }
                AppScreen.SETTINGS -> SettingsScreen(
                    settings = settings,
                    onSettingsChanged = { newSettings ->
                        settings = newSettings
                        settingsManager.saveSettings(newSettings)
                    },
                    onBackClicked = {
                        currentScreen = AppScreen.START
                    }
                )
            }
        }
    }
}

@Composable
fun StartScreen(
    onPlayClicked: () -> Unit,
    onSettingsClicked: () -> Unit,
    onExitClicked: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "KETRIS",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 48.dp)
        )
        
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onPlayClicked,
                modifier = Modifier.width(200.dp)
            ) {
                Text("Play", fontSize = 18.sp)
            }
            
            Button(
                onClick = onSettingsClicked,
                modifier = Modifier.width(200.dp)
            ) {
                Text("Settings", fontSize = 18.sp)
            }
            
            Button(
                onClick = onExitClicked,
                modifier = Modifier.width(200.dp)
            ) {
                Text("Exit", fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: org.example.ketris.core.Settings,
    onSettingsChanged: (org.example.ketris.core.Settings) -> Unit,
    onBackClicked: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Settings",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        // Game Configuration Section
        Text(
            text = "Game Configuration",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("DAS Delay: ${settings.gameConfig.dasDelay}ms")
            Row {
                Button(
                    onClick = { 
                        val newConfig = settings.gameConfig.copy(dasDelay = maxOf(50L, settings.gameConfig.dasDelay - 25L))
                        onSettingsChanged(settings.copy(gameConfig = newConfig))
                    }
                ) { Text("-") }
                Button(
                    onClick = { 
                        val newConfig = settings.gameConfig.copy(dasDelay = minOf(500L, settings.gameConfig.dasDelay + 25L))
                        onSettingsChanged(settings.copy(gameConfig = newConfig))
                    }
                ) { Text("+") }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ARR Delay: ${settings.gameConfig.arrDelay}ms")
            Row {
                Button(
                    onClick = { 
                        val newConfig = settings.gameConfig.copy(arrDelay = maxOf(10L, settings.gameConfig.arrDelay - 10L))
                        onSettingsChanged(settings.copy(gameConfig = newConfig))
                    }
                ) { Text("-") }
                Button(
                    onClick = { 
                        val newConfig = settings.gameConfig.copy(arrDelay = minOf(200L, settings.gameConfig.arrDelay + 10L))
                        onSettingsChanged(settings.copy(gameConfig = newConfig))
                    }
                ) { Text("+") }
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Lock Delay: ${settings.gameConfig.lockDelay}ms")
            Row {
                Button(
                    onClick = { 
                        val newConfig = settings.gameConfig.copy(lockDelay = maxOf(200L, settings.gameConfig.lockDelay - 100L))
                        onSettingsChanged(settings.copy(gameConfig = newConfig))
                    }
                ) { Text("-") }
                Button(
                    onClick = { 
                        val newConfig = settings.gameConfig.copy(lockDelay = minOf(2000L, settings.gameConfig.lockDelay + 100L))
                        onSettingsChanged(settings.copy(gameConfig = newConfig))
                    }
                ) { Text("+") }
            }
        }
        
        // UI Preferences Section
        Text(
            text = "UI Preferences",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sound Enabled")
            Button(
                onClick = { 
                    onSettingsChanged(settings.copy(soundEnabled = !settings.soundEnabled))
                }
            ) { 
                Text(if (settings.soundEnabled) "ON" else "OFF") 
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show Ghost Piece")
            Button(
                onClick = { 
                    onSettingsChanged(settings.copy(showGhostPiece = !settings.showGhostPiece))
                }
            ) { 
                Text(if (settings.showGhostPiece) "ON" else "OFF") 
            }
        }
        
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Theme")
            Button(
                onClick = { 
                    val nextTheme = when (settings.theme) {
                        Theme.DARK -> Theme.LIGHT
                        Theme.LIGHT -> Theme.AUTO
                        Theme.AUTO -> Theme.DARK
                    }
                    val nextColorScheme = when (nextTheme) {
                        Theme.LIGHT -> ColorScheme.light()
                        Theme.DARK -> ColorScheme.dark()
                        Theme.AUTO -> ColorScheme.dark() // Default to dark for now
                    }
                    onSettingsChanged(settings.copy(theme = nextTheme, colorScheme = nextColorScheme))
                }
            ) { 
                Text(settings.theme.name) 
            }
        }
        
        // High Scores Section
        if (settings.highScores.isNotEmpty()) {
            Text(
                text = "High Scores",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            
            settings.highScores.take(5).forEachIndexed { index, score ->
                Text(
                    text = "${index + 1}. ${score.score} pts (Level ${score.level})",
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(onClick = onBackClicked) {
            Text("Back to Menu")
        }
    }
}

@Composable
fun GameScreen(
    gameEngine: GameEngine,
    settings: org.example.ketris.core.Settings,
    onHighScore: (Long, Int, Int) -> Unit,
    onBackToMenu: () -> Unit
) {
    val gameState by gameEngine.gameState.collectAsState()
    val focusRequester = remember { FocusRequester() }
    var showPauseOverlay by remember { mutableStateOf(false) }
    var showGameOverOverlay by remember { mutableStateOf(false) }
    var hasRecordedScore by remember { mutableStateOf(false) }
    
    // Start the game engine when the screen is first displayed
    LaunchedEffect(gameEngine) {
        gameEngine.start()
    }
    
    // Clean up when the composable is disposed
    DisposableEffect(gameEngine) {
        onDispose {
            gameEngine.stop()
        }
    }
    
    // Show overlays based on game state
    LaunchedEffect(gameState.status) {
        showPauseOverlay = gameState.status == GameStatus.PAUSED
        showGameOverOverlay = gameState.status == GameStatus.GAME_OVER
    }
    
    // Record high score when game ends
    LaunchedEffect(gameState.status, gameState.score) {
        if (gameState.status == GameStatus.GAME_OVER && !hasRecordedScore && gameState.score > 0) {
            hasRecordedScore = true
            onHighScore(gameState.score, gameState.level, gameState.linesCleared)
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .focusable()
                .onKeyEvent { keyEvent ->
                    when {
                        showPauseOverlay || showGameOverOverlay -> {
                            // Handle overlay-specific keys
                            when (keyEvent.key) {
                                Key.Escape -> {
                                    if (keyEvent.type == KeyEventType.KeyDown) {
                                        if (showPauseOverlay) {
                                            gameEngine.togglePause()
                                        } else if (showGameOverOverlay) {
                                            onBackToMenu()
                                        }
                                    }
                                    true
                                }
                                else -> false
                            }
                        }
                        else -> handleKeyEvent(keyEvent, gameEngine, settings)
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Request focus when the composable is first composed
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
            }
            
            // Game status and controls
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(onClick = { gameEngine.restart() }) {
                    Text("Restart")
                }
                Button(onClick = { gameEngine.togglePause() }) {
                    Text(when (gameState.status) {
                        GameStatus.RUNNING -> "Pause"
                        GameStatus.PAUSED -> "Resume"
                        GameStatus.GAME_OVER -> "Game Over"
                    })
                }
                Button(onClick = onBackToMenu) {
                    Text("Menu")
                }
            }
            
            // Game info
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp)
            ) {
                Text("Score: ${gameState.score}", fontSize = 16.sp)
                Text("Level: ${gameState.level}", fontSize = 16.sp)
                Text("Lines: ${gameState.linesCleared}", fontSize = 16.sp)
                Text("Status: ${gameState.status}", fontSize = 16.sp)
            }
            
            // Game area with board and side panels
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Hold piece panel
                HoldView(
                    holdPiece = gameState.holdPiece,
                    canHold = gameState.canHold,
                    colorScheme = settings.colorScheme,
                    modifier = Modifier.width(120.dp)
                )
                
                // Main game board
                GameBoard(
                    gameState = gameState,
                    colorScheme = settings.colorScheme
                )
                
                // Next pieces panel
                NextQueueView(
                    nextQueue = gameState.nextQueue,
                    colorScheme = settings.colorScheme,
                    modifier = Modifier.width(120.dp)
                )
            }
            
            // Controls help
            ControlsHelp(
                modifier = Modifier.padding(16.dp)
            )
        }
        
        // Pause overlay
        if (showPauseOverlay) {
            PauseOverlay(
                onResumeClicked = { gameEngine.togglePause() },
                onRestartClicked = { gameEngine.restart() },
                onMenuClicked = onBackToMenu
            )
        }
        
        // Game over overlay
        if (showGameOverOverlay) {
            GameOverOverlay(
                score = gameState.score.toInt(),
                level = gameState.level,
                lines = gameState.linesCleared,
                onRestartClicked = { gameEngine.restart() },
                onMenuClicked = onBackToMenu
            )
        }
        
        // Level up animation overlay
        gameState.levelUpAnimation?.let { animation ->
            val currentTime = System.currentTimeMillis()
            if (animation.isActive(currentTime)) {
                val progress = animation.getProgress(currentTime)
                val alpha = if (progress < 0.8f) {
                    1.0f - (progress / 0.8f) * 0.3f // Fade from 1.0 to 0.7
                } else {
                    0.7f - ((progress - 0.8f) / 0.2f) * 0.7f // Fade from 0.7 to 0.0
                }
                
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "LEVEL ${animation.newLevel}!",
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Yellow.copy(alpha = alpha),
                        style = androidx.compose.ui.text.TextStyle(
                            shadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = alpha * 0.8f),
                                offset = androidx.compose.ui.geometry.Offset(4f, 4f),
                                blurRadius = 8f
                            )
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    onResumeClicked: () -> Unit,
    onRestartClicked: () -> Unit,
    onMenuClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                )
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "PAUSED",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Button(
                onClick = onResumeClicked,
                modifier = Modifier.width(200.dp)
            ) {
                Text("Resume", fontSize = 18.sp)
            }
            
            Button(
                onClick = onRestartClicked,
                modifier = Modifier.width(200.dp)
            ) {
                Text("Restart", fontSize = 18.sp)
            }
            
            Button(
                onClick = onMenuClicked,
                modifier = Modifier.width(200.dp)
            ) {
                Text("Main Menu", fontSize = 18.sp)
            }
            
            Text(
                text = "Press ESC to resume",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun GameOverOverlay(
    score: Int,
    level: Int,
    lines: Int,
    onRestartClicked: () -> Unit,
    onMenuClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                )
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "GAME OVER",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.error
            )
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Text("Final Score: $score", fontSize = 18.sp)
                Text("Level Reached: $level", fontSize = 16.sp)
                Text("Lines Cleared: $lines", fontSize = 16.sp)
            }
            
            Button(
                onClick = onRestartClicked,
                modifier = Modifier.width(200.dp)
            ) {
                Text("Play Again", fontSize = 18.sp)
            }
            
            Button(
                onClick = onMenuClicked,
                modifier = Modifier.width(200.dp)
            ) {
                Text("Main Menu", fontSize = 18.sp)
            }
            
            Text(
                text = "Press ESC to return to menu",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun HoldView(
    holdPiece: TetrominoType?,
    canHold: Boolean,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "HOLD",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Hold piece preview
        Canvas(
            modifier = Modifier.size(80.dp)
        ) {
            val cellSize = size.width / 4f
            
            // Draw background
            drawRect(
                color = Color.Black,
                size = size
            )
            
            // Draw grid lines
            for (i in 0..4) {
                drawLine(
                    color = Color.Gray,
                    start = Offset(i * cellSize, 0f),
                    end = Offset(i * cellSize, size.height),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = Color.Gray,
                    start = Offset(0f, i * cellSize),
                    end = Offset(size.width, i * cellSize),
                    strokeWidth = 1.dp.toPx()
                )
            }
            
            // Draw held piece if present
            holdPiece?.let { type ->
                val shape = Tetromino.getShape(type, 0) // Always show in default rotation
                val color = getTetrominoColor(type, colorScheme)
                val alpha = if (canHold) 1f else 0.5f
                
                // Center the piece in the preview area
                val minX = shape.minOfOrNull { it.x } ?: 0
                val maxX = shape.maxOfOrNull { it.x } ?: 0
                val minY = shape.minOfOrNull { it.y } ?: 0
                val maxY = shape.maxOfOrNull { it.y } ?: 0
                val offsetX = (4 - (maxX - minX + 1)) / 2f - minX
                val offsetY = (4 - (maxY - minY + 1)) / 2f - minY
                
                shape.forEach { point ->
                    val x = point.x + offsetX
                    val y = point.y + offsetY
                    if (x >= 0 && x < 4 && y >= 0 && y < 4) {
                        // Draw drop shadow for hold piece
                        drawRect(
                            color = Color.Black.copy(alpha = 0.2f * alpha),
                            topLeft = Offset(x * cellSize + 1.dp.toPx(), y * cellSize + 1.dp.toPx()),
                            size = Size(cellSize, cellSize)
                        )
                        // Draw main hold piece
                        drawRect(
                            color = color.copy(alpha = alpha),
                            topLeft = Offset(x * cellSize, y * cellSize),
                            size = Size(cellSize, cellSize)
                        )
                        // Draw subtle border for hold piece
                        drawRect(
                            color = color.copy(alpha = alpha * 0.7f),
                            topLeft = Offset(x * cellSize, y * cellSize),
                            size = Size(cellSize, cellSize),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.5.dp.toPx())
                        )
                    }
                }
            }
        }
        
        if (!canHold) {
            Text(
                text = "Used",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun NextQueueView(
    nextQueue: List<TetrominoType>,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "NEXT",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Show up to 5 next pieces
        nextQueue.take(5).forEachIndexed { index, type ->
            val alpha = when (index) {
                0 -> 1f
                1 -> 0.8f
                2 -> 0.6f
                3 -> 0.4f
                else -> 0.3f
            }
            
            Canvas(
                modifier = Modifier
                    .size(60.dp)
                    .padding(vertical = 2.dp)
            ) {
                val cellSize = size.width / 4f
                
                // Draw background
                drawRect(
                    color = Color.Black.copy(alpha = 0.3f),
                    size = size
                )
                
                // Draw piece
                val shape = Tetromino.getShape(type, 0)
                val color = getTetrominoColor(type, colorScheme)
                
                // Center the piece in the preview area
                val minX = shape.minOfOrNull { it.x } ?: 0
                val maxX = shape.maxOfOrNull { it.x } ?: 0
                val minY = shape.minOfOrNull { it.y } ?: 0
                val maxY = shape.maxOfOrNull { it.y } ?: 0
                val offsetX = (4 - (maxX - minX + 1)) / 2f - minX
                val offsetY = (4 - (maxY - minY + 1)) / 2f - minY
                
                shape.forEach { point ->
                    val x = point.x + offsetX
                    val y = point.y + offsetY
                    if (x >= 0 && x < 4 && y >= 0 && y < 4) {
                        // Draw drop shadow for next piece
                        drawRect(
                            color = Color.Black.copy(alpha = 0.15f * alpha),
                            topLeft = Offset(x * cellSize + 1.dp.toPx(), y * cellSize + 1.dp.toPx()),
                            size = Size(cellSize, cellSize)
                        )
                        // Draw main next piece
                        drawRect(
                            color = color.copy(alpha = alpha),
                            topLeft = Offset(x * cellSize, y * cellSize),
                            size = Size(cellSize, cellSize)
                        )
                        // Draw subtle border for next piece
                        drawRect(
                            color = color.copy(alpha = alpha * 0.6f),
                            topLeft = Offset(x * cellSize, y * cellSize),
                            size = Size(cellSize, cellSize),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.5.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ControlsHelp(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CONTROLS",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        val controls = listOf(
            "A/← - Move Left",
            "D/→ - Move Right", 
            "K/↑ - Rotate CW",
            "J/Z - Rotate CCW",
            "S/↓ - Soft Drop",
            "Space - Hard Drop",
            "C/Shift - Hold",
            "P/Esc - Pause"
        )
        
        controls.forEach { control ->
            Text(
                text = control,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun GameBoard(
    gameState: GameState,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    val cellSize = 25.dp
    val boardWidth = cellSize * gameState.grid.width
    val boardHeight = cellSize * gameState.grid.height
    
    Canvas(
        modifier = modifier.size(boardWidth, boardHeight)
    ) {
        val cellSizePx = cellSize.toPx()
        
        // Draw grid background
        drawRect(
            color = Color.Black,
            size = Size(size.width, size.height)
        )
        
        // Draw grid lines
        for (x in 0..gameState.grid.width) {
            drawLine(
                color = Color.Gray,
                start = Offset(x * cellSizePx, 0f),
                end = Offset(x * cellSizePx, size.height),
                strokeWidth = 1.dp.toPx()
            )
        }
        for (y in 0..gameState.grid.height) {
            drawLine(
                color = Color.Gray,
                start = Offset(0f, y * cellSizePx),
                end = Offset(size.width, y * cellSizePx),
                strokeWidth = 1.dp.toPx()
            )
        }
        
        // Draw placed pieces
        val currentTime = System.currentTimeMillis()
        for (y in 0 until gameState.grid.height) {
            for (x in 0 until gameState.grid.width) {
                val cell = gameState.grid.getCell(x, y)
                if (cell != null && !cell.isEmpty) {
                    // Check if this line is being cleared
                    val isLineClearing = gameState.lineClearAnimation?.let { animation ->
                        animation.isActive(currentTime) && y in animation.clearedLines
                    } ?: false
                    
                    val alpha = if (isLineClearing) {
                        val progress = gameState.lineClearAnimation!!.getProgress(currentTime)
                        // Flash effect: alternate between 0.2 and 1.0 alpha, then fade out
                        if (progress < 0.6f) {
                            if ((progress * 10).toInt() % 2 == 0) 1.0f else 0.2f
                        } else {
                            1.0f - ((progress - 0.6f) / 0.4f) // Fade out in last 40%
                        }
                    } else {
                        1.0f
                    }
                    
                    // Draw drop shadow
                    drawRect(
                        color = Color.Black.copy(alpha = 0.3f * alpha),
                        topLeft = Offset(x * cellSizePx + 2.dp.toPx(), y * cellSizePx + 2.dp.toPx()),
                        size = Size(cellSizePx, cellSizePx)
                    )
                    // Draw main piece
                    drawRect(
                        color = getTetrominoColor(cell.type, colorScheme).copy(alpha = alpha),
                        topLeft = Offset(x * cellSizePx, y * cellSizePx),
                        size = Size(cellSizePx, cellSizePx)
                    )
                    // Draw highlight border
                    drawRect(
                        color = getTetrominoColor(cell.type, colorScheme).copy(alpha = 0.8f * alpha),
                        topLeft = Offset(x * cellSizePx, y * cellSizePx),
                        size = Size(cellSizePx, cellSizePx),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                    )
                }
            }
        }
        
        // Draw ghost piece
        gameState.activePiece?.let { activePiece ->
            val ghostPiece = RulesEngine.calculateGhostPiece(gameState.grid, activePiece)
            ghostPiece.getAbsolutePositions().forEach { pos ->
                if (pos.x >= 0 && pos.x < gameState.grid.width && pos.y >= 0 && pos.y < gameState.grid.height) {
                    drawRect(
                        color = getTetrominoColor(ghostPiece.type, colorScheme).copy(alpha = 0.3f),
                        topLeft = Offset(pos.x * cellSizePx, pos.y * cellSizePx),
                        size = Size(cellSizePx, cellSizePx)
                    )
                }
            }
        }
        
        // Draw active piece
        gameState.activePiece?.let { activePiece ->
            activePiece.getAbsolutePositions().forEach { pos ->
                if (pos.x >= 0 && pos.x < gameState.grid.width && pos.y >= 0 && pos.y < gameState.grid.height) {
                    // Draw drop shadow for active piece
                    drawRect(
                        color = Color.Black.copy(alpha = 0.4f),
                        topLeft = Offset(pos.x * cellSizePx + 2.dp.toPx(), pos.y * cellSizePx + 2.dp.toPx()),
                        size = Size(cellSizePx, cellSizePx)
                    )
                    // Draw main active piece
                    drawRect(
                        color = getTetrominoColor(activePiece.type, colorScheme),
                        topLeft = Offset(pos.x * cellSizePx, pos.y * cellSizePx),
                        size = Size(cellSizePx, cellSizePx)
                    )
                    // Draw highlight border for active piece
                    drawRect(
                        color = Color.White.copy(alpha = 0.6f),
                        topLeft = Offset(pos.x * cellSizePx, pos.y * cellSizePx),
                        size = Size(cellSizePx, cellSizePx),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }
    }
}

fun getTetrominoColor(type: TetrominoType?, colorScheme: ColorScheme): Color {
    return when (type) {
        TetrominoType.I -> Color(colorScheme.colorI.parseHexColor())
        TetrominoType.O -> Color(colorScheme.colorO.parseHexColor())
        TetrominoType.T -> Color(colorScheme.colorT.parseHexColor())
        TetrominoType.J -> Color(colorScheme.colorJ.parseHexColor())
        TetrominoType.L -> Color(colorScheme.colorL.parseHexColor())
        TetrominoType.S -> Color(colorScheme.colorS.parseHexColor())
        TetrominoType.Z -> Color(colorScheme.colorZ.parseHexColor())
        null -> Color(colorScheme.colorEmpty.parseHexColor())
    }
}

/**
 * Parse hex color string to ARGB Long value for Compose Color.
 */
private fun String.parseHexColor(): Long {
    val hex = removePrefix("#")
    return when (hex.length) {
        6 -> (0xFF000000L or hex.toLong(16)) // Add full alpha
        8 -> hex.toLong(16) // Already includes alpha
        else -> 0xFF000000L // Default to black with full alpha
    }
}

fun handleKeyEvent(keyEvent: KeyEvent, gameEngine: GameEngine, settings: org.example.ketris.core.Settings): Boolean {
    // Handle both key press and key release events
    val inputState = when (keyEvent.type) {
        KeyEventType.KeyDown -> InputState.PRESSED
        KeyEventType.KeyUp -> InputState.RELEASED
        else -> return false
    }

    // Map key to input intent using configurable key bindings
    val inputIntent = when {
        matchesBinding(keyEvent, settings.keyBindings["Left"]) -> InputIntent.Left
        matchesBinding(keyEvent, settings.keyBindings["Right"]) -> InputIntent.Right
        matchesBinding(keyEvent, settings.keyBindings["RotateCW"]) -> InputIntent.RotateCW
        matchesBinding(keyEvent, settings.keyBindings["RotateCCW"]) -> InputIntent.RotateCCW
        matchesBinding(keyEvent, settings.keyBindings["SoftDrop"]) -> InputIntent.SoftDrop
        matchesBinding(keyEvent, settings.keyBindings["HardDrop"]) -> InputIntent.HardDrop
        matchesBinding(keyEvent, settings.keyBindings["Hold"]) -> InputIntent.Hold
        matchesBinding(keyEvent, settings.keyBindings["Pause"]) -> InputIntent.Pause
        else -> return false
    }

    val inputEvent = InputEvent(inputIntent, inputState)
    gameEngine.processInput(inputEvent)
    return true
}

private fun matchesBinding(keyEvent: KeyEvent, keyBinding: org.example.ketris.core.KeyBinding?): Boolean {
    if (keyBinding == null) return false

    // Compare against numeric keyCode and the Key's string name
    val code = keyEvent.key.keyCode.toString()
    val name = keyEvent.key.toString()

    if (code == keyBinding.primary || code == keyBinding.secondary) return true
    if (name == keyBinding.primary || name == keyBinding.secondary) return true

    // Common aliases to improve cross-platform robustness
    return when (keyEvent.key) {
        Key.DirectionLeft -> listOf("37", "DirectionLeft").any { it == keyBinding.primary || it == keyBinding.secondary }
        Key.DirectionRight -> listOf("39", "DirectionRight").any { it == keyBinding.primary || it == keyBinding.secondary }
        Key.DirectionUp -> listOf("38", "DirectionUp").any { it == keyBinding.primary || it == keyBinding.secondary }
        Key.DirectionDown -> listOf("40", "DirectionDown").any { it == keyBinding.primary || it == keyBinding.secondary }
        Key.Escape -> listOf("27", "Escape").any { it == keyBinding.primary || it == keyBinding.secondary }
        Key.ShiftLeft, Key.ShiftRight -> listOf("16", "ShiftLeft", "ShiftRight").any { it == keyBinding.primary || it == keyBinding.secondary }
        Key.Spacebar -> listOf("Spacebar", "32").any { it == keyBinding.primary || it == keyBinding.secondary }
        else -> false
    }
}