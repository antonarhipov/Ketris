# Ketris (Tetris) — Implementation Task Checklist (Kotlin + Compose Multiplatform)

This is a pragmatic, step-by-step checklist to implement a Tetris-like game using Kotlin and Compose Multiplatform (starting with Desktop/JVM, allowing future expansion to other targets). Tick items as you complete them.

1. Initialize/verify project setup
   - [x] Ensure Compose Multiplatform plugin and Kotlin versions are up to date in gradle/libs.versions.toml and build.gradle.kts (Kotlin 2.2.10, Compose 1.8.2, 2025-09-16)
   - [x] Add commonMain source set to composeApp if not present (for shared game logic) (Created composeApp/src/commonMain/kotlin, 2025-09-16)
   - [x] Confirm Desktop (JVM) target runs via `./gradlew :composeApp:run` (Build successful, 2025-09-16)
   - [x] Define package name and app name (e.g., org.example.ketris, "Ketris") (Configured in main.kt and build.gradle.kts, 2025-09-16)

2. Create core game module (shared)
   - [x] In composeApp/src/commonMain/kotlin, create package `org.example.ketris.core` (Created package structure, 2025-09-16)
   - [x] Define board dimensions constants (10x20 visible, optional hidden rows) (Constants.kt with board dimensions and game constants, 2025-09-16)
   - [x] Define Tetromino shapes (I, O, T, J, L, S, Z) as cell offsets for 4 rotation states (Tetromino.kt with all 7 pieces and rotation states, 2025-09-16)
   - [x] Implement Super Rotation System (SRS) wall-kick tables (SRS.kt with complete wall-kick tables for I and JLSTZ pieces, 2025-09-16)
   - [x] Implement 7-bag randomizer for piece generation (PieceGenerator.kt with fair distribution system, 2025-09-16)

3. Model game state
   - [x] Data classes: Cell, Point(x,y), Grid(width, height, cells), ActivePiece(type, rotation, position) (GameState.kt, 2025-09-16)
   - [x] GameState: grid, activePiece, holdPiece, nextQueue, canHold, score, level, linesCleared, combo, b2b, status(Running/Paused/GameOver) (GameState.kt, 2025-09-16)
   - [x] Configuration: gravity curve per level, lock delay, DAS, ARR, soft/hard drop speeds (GameState.kt, 2025-09-16)

4. Implement rules engine (pure functions)
   - [x] Spawn logic (piece spawn position, validity checks) (RulesEngine.kt with comprehensive game mechanics, 2025-09-16)
   - [x] Movement and rotation with collision detection and SRS kicks (RulesEngine.kt with comprehensive game mechanics, 2025-09-16)
   - [x] Line clear detection (single/double/triple/tetris) and grid compaction (RulesEngine.kt with comprehensive game mechanics, 2025-09-16)
   - [x] Lock delay handling (reset on movement/rotation per rules) (RulesEngine.kt with comprehensive game mechanics, 2025-09-16)
   - [x] Hold mechanics (swap once per piece) (RulesEngine.kt with comprehensive game mechanics, 2025-09-16)
   - [x] Ghost piece calculation (RulesEngine.kt with comprehensive game mechanics, 2025-09-16)
   - [x] Game over detection (RulesEngine.kt with comprehensive game mechanics, 2025-09-16)

5. Scoring and level progression
   - [x] Implement scoring table (soft-drop, hard-drop, line clears) (Already implemented in RulesEngine.kt, 2025-09-16)
   - [x] Combo and back-to-back rules (Already implemented in RulesEngine.kt, 2025-09-16)
   - [x] Level progression by lines cleared and gravity tuning (Already implemented in GameState.kt and RulesEngine.kt, 2025-09-16)

6. Input model and repeat behavior
   - [x] Define input intents: Left, Right, RotateCW, RotateCCW, Rotate180 (optional), SoftDrop, HardDrop, Hold, Pause (InputIntent.kt, 2025-09-16)
   - [x] Implement DAS (Delayed Auto Shift) and ARR (Auto Repeat Rate) in a platform-agnostic way (InputManager.kt, 2025-09-16)
   - [x] Debounce and simultaneous key handling rules (InputProcessor.kt with integrated timing system, 2025-09-16)

7. Game loop and timing
   - [x] Implement a tick-based loop using Kotlin coroutines and Compose frame clock (GameEngine.kt with coroutine-based game loop, 2025-09-16)
   - [x] Gravity step per tick; integrate lock delay and input repeat timing (Integrated gravity timing, lock delay, and DAS/ARR in GameEngine, 2025-09-16)
   - [x] Pause/resume handling within loop (Pause/resume functionality with proper timer reset, 2025-09-16)

8. Architecture and state management
   - [x] Use unidirectional data flow (MVI/Redux-like) with immutable GameState and reducers (GameAction, GameReducer with centralized state transitions, 2025-09-16)
   - [x] Provide a GameEngine facade exposing intents and a flow/state for UI (StateFlow exposure, action dispatch methods, 2025-09-16)
   - [x] Ensure all core logic is pure and testable in commonMain (RulesEngine pure functions, GameReducer pure, side effects isolated in GameEngine, 2025-09-16)

9. Desktop UI (Compose)
   - [x] Create Composables: GameScreen, BoardView, NextQueueView, HoldView, ScorePanel, ControlsHelp (App.kt with complete UI layout, HoldView, NextQueueView, ControlsHelp composables, 2025-09-16)
   - [x] Draw grid and cells with Canvas; add simple color palette for pieces (GameBoard with Canvas rendering and getTetrominoColor palette, 2025-09-16)
   - [x] Render active piece and ghost piece (Active piece and ghost piece rendering in GameBoard, 2025-09-16)
   - [ ] Simple animations for line clear (fade/flash) and piece lock (optional) (Would require core engine changes for animation state tracking)

10. Keyboard input (Desktop)
   - [x] Map keys: A/Left, D/Right, K/Up for CW, J/Z for CCW, Space for HardDrop, S/Down for SoftDrop, C/Shift for Hold, P/Esc for Pause (handleKeyEvent function with complete key mapping, 2025-09-16)
   - [x] Integrate with game engine intents and DAS/ARR (Key press/release events integrated with InputProcessor and GameEngine, 2025-09-16)

11. UI shell and navigation
   - [x] Add Start screen with Play, Settings, Exit (StartScreen with navigation to game/settings/exit, 2025-09-16)
   - [x] In-game overlay for Pause and Game Over with Restart option (PauseOverlay and GameOverOverlay with restart/menu options, 2025-09-16)
   - [x] Basic window sizing and scaling; keep board visible and centered (Window sized 1000x800dp, resizable, board centered, 2025-09-16)

12. Settings and persistence
   - [x] Settings model (key bindings, DAS/ARR, lock delay, sound on/off) (Settings.kt with comprehensive configuration, 2025-09-16)
   - [x] Persist settings (e.g., to a JSON file on Desktop) (SettingsManager.kt with JSON serialization to ~/.ketris/settings.json, 2025-09-16)
   - [x] High scores table (persist top N with timestamp, level) (HighScore data class with automatic tracking and top 10 persistence, 2025-09-16)

13. [SKIP] Sound effects (optional first pass)
   - [SKIP] Add minimal SFX: move, rotate, line clear, hard drop, level up, game over
   - [SKIP] Abstract sound engine to allow cross-platform replacement later

14. Visual polish
   - [x] Piece color theming and light/dark mode (Theme enum, ColorScheme data class, theme toggle in settings, 2025-09-16)
   - [x] Subtle drop shadow or outline for readability (Drop shadows and borders for all pieces, 2025-09-16)
   - [x] Smooth animations for line clears and level up (Line clear flash/fade animation, level up overlay, 2025-09-16)

15. Error handling and edge cases
   - [x] Prevent input during game over; confirm restart resets state fully (Added game status checks to all GameEngine action methods, GameReducer blocks actions during game over, restart properly resets state, 2025-09-16)
   - [x] Handle impossible spawns with immediate game over (Already implemented in GameReducer SpawnNextPiece action, RulesEngine.spawnPiece returns null for blocked spawns, 2025-09-16)
   - [x] Ensure rotation kicks don’t cause out-of-bounds indexing (Done: 2026-06-07)

16. Testing (unit + integration)
   - [x] Unit tests for: collision, rotation (SRS), line clears, gravity/lock delay, hold/queue rules, scoring (Done: 2026-06-07)
   - [x] Property-based tests (e.g., piece moves never overlap/escape bounds) (Done: 2026-06-07)
   - [x] Deterministic tests using seeded randomizer for 7-bag (Done: 2026-06-07)
   - [ ] Simple UI tests for key bindings and pause/resume

17. Documentation
   - [ ] Update README with run instructions, controls, settings, and screenshots/GIF
   - [ ] Document architecture (core vs UI) and contribution guide

18. Infrastructure and maintenance
   - [x] Update Gradle version to be compatible with Java 25 (Done: 2026-06-07)


Notes
- Start with Desktop target for fastest iteration; keep core logic in commonMain for future portability.
- Prefer pure functions and immutable state in core for easy testing and predictability.
- Use 7-bag randomizer and SRS to match common modern Tetris behavior.
