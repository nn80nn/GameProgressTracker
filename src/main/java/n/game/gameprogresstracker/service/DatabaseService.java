package n.game.gameprogresstracker.service;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import n.game.gameprogresstracker.model.Game;
import n.game.gameprogresstracker.model.Game.GameStatus;

public class DatabaseService {
    private static DatabaseService instance;
    private static final String DB_URL = "jdbc:sqlite:gametracker.db";

    private DatabaseService() {}

    public static DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }

    public void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            createTables(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка инициализации базы данных", e);
        }
    }

    private void createTables(Connection conn) throws SQLException {
        String createGamesTable = """
            CREATE TABLE IF NOT EXISTS games (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                genre TEXT,
                platform TEXT,
                status TEXT NOT NULL,
                date_added TEXT NOT NULL,
                date_started TEXT,
                date_completed TEXT,
                hours_played INTEGER DEFAULT 0,
                rating INTEGER,
                notes TEXT,
                cover_image_path TEXT,
                has_dlc BOOLEAN DEFAULT FALSE,
                completion_percentage INTEGER DEFAULT 0
            )
        """;

        String createSessionsTable = """
            CREATE TABLE IF NOT EXISTS game_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                game_id INTEGER NOT NULL,
                start_time TEXT NOT NULL,
                end_time TEXT,
                notes TEXT,
                FOREIGN KEY (game_id) REFERENCES games (id)
            )
        """;

        conn.createStatement().execute(createGamesTable);
        conn.createStatement().execute(createSessionsTable);
    }

    public void saveGame(Game game) {
        String sql = """
            INSERT INTO games (title, genre, platform, status, date_added, date_started, 
                             date_completed, hours_played, rating, notes, cover_image_path, 
                             has_dlc, completion_percentage)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, game.getTitle());
            stmt.setString(2, game.getGenre());
            stmt.setString(3, game.getPlatform());
            stmt.setString(4, game.getStatus().name());
            stmt.setString(5, game.getDateAdded().toString());
            stmt.setString(6, game.getDateStarted() != null ? game.getDateStarted().toString() : null);
            stmt.setString(7, game.getDateCompleted() != null ? game.getDateCompleted().toString() : null);
            stmt.setInt(8, game.getHoursPlayed());
            stmt.setInt(9, game.getRating());
            stmt.setString(10, game.getNotes());
            stmt.setString(11, game.getCoverImagePath());
            stmt.setBoolean(12, game.isHasDLC());
            stmt.setInt(13, game.getCompletionPercentage());

            stmt.executeUpdate();

            // Получаем сгенерированный ID
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    game.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка сохранения игры", e);
        }
    }

    public List<Game> getAllGames() {
        List<Game> games = new ArrayList<>();
        String sql = "SELECT * FROM games ORDER BY date_added DESC";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Game game = mapResultSetToGame(rs);
                games.add(game);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка загрузки игр", e);
        }

        return games;
    }

    public void updateGame(Game game) {
        String sql = """
            UPDATE games SET title = ?, genre = ?, platform = ?, status = ?,
                           date_started = ?, date_completed = ?, hours_played = ?,
                           rating = ?, notes = ?, completion_percentage = ?
            WHERE id = ?
        """;

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, game.getTitle());
            stmt.setString(2, game.getGenre());
            stmt.setString(3, game.getPlatform());
            stmt.setString(4, game.getStatus().name());
            stmt.setString(5, game.getDateStarted() != null ? game.getDateStarted().toString() : null);
            stmt.setString(6, game.getDateCompleted() != null ? game.getDateCompleted().toString() : null);
            stmt.setInt(7, game.getHoursPlayed());
            stmt.setInt(8, game.getRating());
            stmt.setString(9, game.getNotes());
            stmt.setInt(10, game.getCompletionPercentage());
            stmt.setLong(11, game.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка обновления игры", e);
        }
    }

    public void deleteGame(Long gameId) {
        String sql = "DELETE FROM games WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, gameId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления игры", e);
        }
    }

    private Game mapResultSetToGame(ResultSet rs) throws SQLException {
        Game game = new Game();
        game.setId(rs.getLong("id"));
        game.setTitle(rs.getString("title"));
        game.setGenre(rs.getString("genre"));
        game.setPlatform(rs.getString("platform"));
        game.setStatus(GameStatus.valueOf(rs.getString("status")));
        game.setDateAdded(LocalDateTime.parse(rs.getString("date_added")));

        String dateStarted = rs.getString("date_started");
        if (dateStarted != null) {
            game.setDateStarted(LocalDateTime.parse(dateStarted));
        }

        String dateCompleted = rs.getString("date_completed");
        if (dateCompleted != null) {
            game.setDateCompleted(LocalDateTime.parse(dateCompleted));
        }

        game.setHoursPlayed(rs.getInt("hours_played"));
        game.setRating(rs.getInt("rating"));
        game.setNotes(rs.getString("notes"));
        game.setCoverImagePath(rs.getString("cover_image_path"));
        game.setHasDLC(rs.getBoolean("has_dlc"));
        game.setCompletionPercentage(rs.getInt("completion_percentage"));

        return game;
    }
}