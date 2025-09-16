# Ketris

A modern Tetris implementation built with Kotlin and Compose Multiplatform, featuring authentic gameplay mechanics, smooth animations, and cross-platform compatibility.

## Features

- **Authentic Tetris Gameplay**: Implements the Super Rotation System (SRS) with proper wall kicks
- **7-Bag Randomizer**: Fair piece distribution ensuring each piece appears once per bag
- **Modern UI**: Clean, responsive interface built with Compose Multiplatform
- **Smooth Animations**: Line clear effects, level up notifications, and piece drop shadows
- **Customizable Settings**: Adjustable DAS/ARR, key bindings, themes, and gameplay options
- **High Score Tracking**: Persistent leaderboard with timestamps and level information
- **Hold System**: Hold pieces for strategic play
- **Ghost Piece**: Visual preview of where pieces will land
- **Progressive Difficulty**: Increasing speed and challenge as you level up

## Quick Start

### Prerequisites

- Java 17 or higher
- Kotlin 2.2.10+
- Compose Multiplatform 1.8.2+

### Running the Game

**From Terminal:**
```bash
# macOS/Linux
./gradlew :composeApp:run

# Windows
.\gradlew.bat :composeApp:run
```

**From IDE:**
Open the project in IntelliJ IDEA or Android Studio and run the `composeApp:run` configuration.

## Controls

### Default Key Bindings

| Action | Primary Key | Alternative |
|--------|-------------|-------------|
| Move Left | A | ← (Left Arrow) |
| Move Right | D | → (Right Arrow) |
| Rotate Clockwise | K | ↑ (Up Arrow) |
| Rotate Counter-Clockwise | J | Z |
| Soft Drop | S | ↓ (Down Arrow) |
| Hard Drop | Space | - |
| Hold Piece | C | Shift |
| Pause/Resume | P | Escape |

### Gameplay Tips

- **Hold System**: Use hold (C/Shift) to save pieces for later - you can only hold once per piece
- **Ghost Piece**: The translucent piece shows where your current piece will land
- **T-Spins**: Advanced players can perform T-spin maneuvers for bonus points
- **Back-to-Back**: Consecutive Tetrises (4-line clears) give bonus points
- **Combos**: Clearing lines consecutively increases your combo multiplier

## Settings

Access settings from the main menu to customize:

### Input Settings
- **DAS (Delayed Auto Shift)**: Initial delay before auto-repeat (default: 167ms)
- **ARR (Auto Repeat Rate)**: Speed of auto-repeat (default: 33ms)
- **Lock Delay**: Time before piece locks after landing (default: 500ms)
- **Custom Key Bindings**: Remap any action to your preferred keys

### Visual Settings
- **Theme**: Light/Dark mode toggle
- **Ghost Piece**: Enable/disable the preview piece
- **Next Queue Size**: Number of upcoming pieces to show (1-7)
- **Animations**: Toggle line clear and level up effects

### Gameplay Settings
- **Starting Level**: Begin at higher levels for increased challenge
- **Lines Per Level**: Customize level progression speed
- **Hold System**: Enable/disable the hold feature

## Architecture

Ketris follows a clean, modular architecture designed for maintainability and testability:

### Core Architecture (commonMain)

```
org.example.ketris.core/
├── GameState.kt          # Immutable game state
├── GameEngine.kt         # Main game loop and timing
├── GameReducer.kt        # Pure state transitions (MVI/Redux pattern)
├── RulesEngine.kt        # Pure game logic functions
├── Tetromino.kt          # Piece definitions and rotations
├── SRS.kt               # Super Rotation System implementation
├── PieceGenerator.kt     # 7-bag randomizer
├── InputProcessor.kt     # DAS/ARR input handling
└── Settings.kt          # Configuration and persistence
```

### Platform-Specific (jvmMain)

```
org.example.ketris/
├── App.kt               # Compose UI components
├── main.kt              # Application entry point
└── SettingsManager.kt   # Platform-specific persistence
```

### Key Design Principles

1. **Unidirectional Data Flow**: All state changes flow through the GameReducer
2. **Pure Functions**: Core game logic is stateless and easily testable
3. **Immutable State**: GameState is immutable, preventing bugs and enabling time travel
4. **Separation of Concerns**: UI, game logic, and platform code are clearly separated
5. **Cross-Platform Ready**: Core logic in commonMain can target any platform

### State Management

The game uses an MVI (Model-View-Intent) architecture:

- **Model**: `GameState` represents the entire game state
- **View**: Compose UI observes state changes via `StateFlow`
- **Intent**: User actions become `GameAction`s processed by `GameReducer`

```kotlin
// Example state transition
val newState = GameReducer.reduce(currentState, GameAction.MoveLeft)
```

## Testing

Run the comprehensive test suite:

```bash
./gradlew test
```

### Test Coverage

- **Unit Tests**: Core game mechanics, collision detection, line clearing
- **Property-Based Tests**: Boundary conditions and edge cases
- **Integration Tests**: Full game scenarios and state transitions
- **Input Tests**: Key bindings, DAS/ARR timing, pause/resume

## Contributing

### Development Setup

1. Clone the repository
2. Open in IntelliJ IDEA with Kotlin Multiplatform plugin
3. Run `./gradlew build` to ensure everything compiles
4. Run tests with `./gradlew test`

### Code Style

- Follow Kotlin coding conventions
- Use meaningful variable and function names
- Add KDoc comments for public APIs
- Keep functions pure when possible
- Prefer immutable data structures

### Adding Features

1. **Core Logic**: Add pure functions to `RulesEngine.kt`
2. **State Changes**: Add new `GameAction`s and handle in `GameReducer.kt`
3. **UI**: Create Compose components in `App.kt`
4. **Settings**: Add configuration options to `Settings.kt`
5. **Tests**: Write tests for new functionality

### Submitting Changes

1. Create a feature branch
2. Write tests for new functionality
3. Ensure all tests pass
4. Update documentation if needed
5. Submit a pull request

## Roadmap

- [ ] Mobile platform support (Android/iOS)
- [ ] Online multiplayer
- [ ] Custom game modes (Sprint, Ultra, etc.)
- [ ] Sound effects and music
- [ ] Replay system
- [ ] Tournament mode
- [ ] Custom themes and skins

## License

This project is open source. See LICENSE file for details.

## Acknowledgments

- Tetris gameplay mechanics based on the Tetris Guideline
- Super Rotation System (SRS) implementation
- 7-bag randomizer for fair piece distribution
- Built with Kotlin Multiplatform and Compose