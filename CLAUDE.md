# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Development Commands

### Building and Running
- **Compile project**: `mvn clean compile`
- **Run application**: `mvn javafx:run`
- **Package JAR**: `mvn clean package`
- **Run tests**: `mvn test`
- **Create native installer**: `mvn clean package && mvn jpackage:jpackage`

### Running with JavaFX modules (if needed)
```bash
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -jar target/game-progress-tracker-1.0.0.jar
```

## Project Architecture

### Technology Stack
- **Java 17+** with modular system (module-info.java)
- **JavaFX 19** for GUI with FXML-based UI design
- **SQLite** database with automatic initialization
- **Maven** build system with platform profiles
- **Key Libraries**: Jackson (JSON), OkHttp (HTTP), ControlsFX (UI components)

### Package Structure
- `n.game.gameprogresstracker` - main package (note: unusual namespace)
- `controller/` - JavaFX FXML controllers with Russian UI text
- `model/` - Domain models (Game, GameSession)
- `service/` - Business logic services using singleton pattern

### Core Architecture Patterns
- **Singleton Services**: All services use getInstance() pattern
- **MVC Pattern**: Controllers handle UI, Services handle business logic
- **Service Manager**: ApplicationManager coordinates all services with graceful shutdown
- **FXML-based UI**: All dialogs and windows defined in FXML files

### Database Layer
- SQLite database auto-created on first run as `gametracker.db`
- DatabaseService handles all SQL operations
- Automatic database initialization and schema management

### Key Services
- **ApplicationManager**: Singleton coordinator for all services with shutdown hooks
- **DatabaseService**: SQLite operations and schema management
- **GameService**: Core game CRUD operations and statistics
- **SteamApiService**: Steam API integration with async operations
- **ExportImportService**: JSON/CSV export functionality
- **GameBackupService**: Automatic backup system
- **SettingsService**: JSON-based settings in `settings.json`

### UI Architecture
- Russian language interface throughout application
- Context menus on table rows for game operations
- Modal dialogs for add/edit operations
- Real-time filtering and search in main table
- Statistics dialog with charts and metrics

### Data Models
- **Game**: Core entity with status enum, completion tracking, ratings (1-10)
- **GameSession**: Time tracking for gaming sessions
- Automatic date tracking (added, started, completed)
- Cover image storage in `covers/` directory

### Module System
The project uses Java modules with exports defined in module-info.java. Note the unusual package naming convention using `n.game.gameprogresstracker`.

### Platform Considerations
- Maven profiles for Windows, Mac, and Linux
- Platform-specific JavaFX dependencies
- Native installer support via jpackage plugin