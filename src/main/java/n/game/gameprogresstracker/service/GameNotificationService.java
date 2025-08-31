package n.game.gameprogresstracker.service;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;
import n.game.gameprogresstracker.model.Game;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameNotificationService {
    private final ScheduledExecutorService scheduler;
    private final GameService gameService;

    public GameNotificationService() {
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.gameService = new GameService();
    }

    /**
     * Запуск проверки уведомлений
     */
    public void startNotifications() {
        // Проверяем каждый час
        scheduler.scheduleAtFixedRate(this::checkForNotifications, 0, 1, TimeUnit.HOURS);
    }

    private void checkForNotifications() {
        Platform.runLater(() -> {
            checkForLongUnplayedGames();
            checkForNearCompletionGames();
        });
    }

    /**
     * Уведомления о долго не запускавшихся играх
     */
    private void checkForLongUnplayedGames() {
        gameService.getAllGames().stream()
                .filter(game -> game.getStatus() == Game.GameStatus.IN_PROGRESS)
                .filter(game -> {
                    if (game.getDateStarted() == null) return false;
                    long daysSinceStarted = ChronoUnit.DAYS.between(
                            game.getDateStarted(), LocalDateTime.now());
                    return daysSinceStarted >= 7; // Неделя без игры
                })
                .forEach(game -> {
                    showNotification("Давно не играли",
                            "Вы не играли в \"" + game.getTitle() + "\" уже больше недели!");
                });
    }

    /**
     * Уведомления о почти завершенных играх
     */
    private void checkForNearCompletionGames() {
        gameService.getAllGames().stream()
                .filter(game -> game.getStatus() == Game.GameStatus.IN_PROGRESS)
                .filter(game -> game.getCompletionPercentage() >= 80 && game.getCompletionPercentage() < 100)
                .forEach(game -> {
                    showNotification("Почти завершено",
                            "\"" + game.getTitle() + "\" завершена на " +
                                    game.getCompletionPercentage() + "%!");
                });
    }

    private void showNotification(String title, String message) {
        Notifications.create()
                .title(title)
                .text(message)
                .hideAfter(Duration.seconds(5))
                .position(Pos.BOTTOM_RIGHT)
                .show();
    }

    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}