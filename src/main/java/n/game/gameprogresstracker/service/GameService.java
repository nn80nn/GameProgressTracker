package n.game.gameprogresstracker.service;

import java.util.List;
import java.util.stream.Collectors;
import n.game.gameprogresstracker.model.Game;
import n.game.gameprogresstracker.model.Game.GameStatus;

public class GameService {
    private final DatabaseService databaseService;

    public GameService() {
        this.databaseService = DatabaseService.getInstance();
    }

    public void addGame(Game game) {
        validateGame(game);
        databaseService.saveGame(game);
    }

    public List<Game> getAllGames() {
        return databaseService.getAllGames();
    }

    public List<Game> getGamesByStatus(GameStatus status) {
        return getAllGames().stream()
                .filter(game -> game.getStatus() == status)
                .collect(Collectors.toList());
    }

    public List<Game> getGamesByGenre(String genre) {
        return getAllGames().stream()
                .filter(game -> genre.equals(game.getGenre()))
                .collect(Collectors.toList());
    }

    public void updateGameProgress(Long gameId, int percentage, int hoursPlayed) {
        List<Game> games = getAllGames();
        Game game = games.stream()
                .filter(g -> g.getId().equals(gameId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Игра не найдена"));

        game.setCompletionPercentage(percentage);
        game.setHoursPlayed(hoursPlayed);

        if (percentage == 100 && game.getStatus() != GameStatus.COMPLETED) {
            game.setStatus(GameStatus.COMPLETED);
        } else if (percentage > 0 && game.getStatus() == GameStatus.NOT_STARTED) {
            game.setStatus(GameStatus.IN_PROGRESS);
        }

        databaseService.updateGame(game);
    }

    public void updateGame(Game game) {
        validateGame(game);
        databaseService.updateGame(game);
    }

    public void deleteGame(Long gameId) {
        databaseService.deleteGame(gameId);
    }

    private void validateGame(Game game) {
        if (game.getTitle() == null || game.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Название игры не может быть пустым");
        }
    }

    // Статистика
    public GameStatistics getStatistics() {
        List<Game> allGames = getAllGames();
        return new GameStatistics(allGames);
    }

    public static class GameStatistics {
        private final int totalGames;
        private final int completedGames;
        private final int inProgressGames;
        private final int totalHoursPlayed;
        private final double averageRating;

        public GameStatistics(List<Game> games) {
            this.totalGames = games.size();
            this.completedGames = (int) games.stream().filter(Game::isCompleted).count();
            this.inProgressGames = (int) games.stream().filter(Game::isInProgress).count();
            this.totalHoursPlayed = games.stream().mapToInt(Game::getHoursPlayed).sum();
            this.averageRating = games.stream()
                    .filter(g -> g.getRating() > 0)
                    .mapToInt(Game::getRating)
                    .average()
                    .orElse(0.0);
        }

        // Геттеры
        public int getTotalGames() { return totalGames; }
        public int getCompletedGames() { return completedGames; }
        public int getInProgressGames() { return inProgressGames; }
        public int getTotalHoursPlayed() { return totalHoursPlayed; }
        public double getAverageRating() { return averageRating; }
        public double getCompletionRate() {
            return totalGames > 0 ? (double) completedGames / totalGames * 100 : 0;
        }
    }
}