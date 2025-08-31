package n.game.gameprogresstracker.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import n.game.gameprogresstracker.service.GameService;
import n.game.gameprogresstracker.service.ThemeService;
import n.game.gameprogresstracker.model.Game.GameStatus;

import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class StatisticsDialogController implements Initializable {

    @FXML private Label totalGamesLabel;
    @FXML private Label completedGamesLabel;
    @FXML private Label inProgressLabel;
    @FXML private Label totalHoursLabel;
    @FXML private Label averageRatingLabel;
    @FXML private Label completionRateLabel;
    @FXML private PieChart statusChart;
    
    private Stage dialogStage;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Инициализация выполняется в setStatistics()
    }

    public void setStatistics(GameService.GameStatistics statistics) {
        totalGamesLabel.setText(String.valueOf(statistics.getTotalGames()));
        completedGamesLabel.setText(String.valueOf(statistics.getCompletedGames()));
        inProgressLabel.setText(String.valueOf(statistics.getInProgressGames()));
        totalHoursLabel.setText(statistics.getTotalHoursPlayed() + " ч");
        averageRatingLabel.setText(String.format("%.1f/10", statistics.getAverageRating()));
        completionRateLabel.setText(String.format("%.1f%%", statistics.getCompletionRate()));

        // Создание диаграммы статусов
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        // Здесь нужно получить данные по статусам из сервиса
        // Для примера добавляю статичные данные
        pieChartData.add(new PieChart.Data("Завершены", statistics.getCompletedGames()));
        pieChartData.add(new PieChart.Data("В процессе", statistics.getInProgressGames()));
        pieChartData.add(new PieChart.Data("Остальные",
                statistics.getTotalGames() - statistics.getCompletedGames() - statistics.getInProgressGames()));

        statusChart.setData(pieChartData);
        statusChart.setTitle("Распределение игр по статусам");
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
        applyCurrentTheme();
    }

    private void applyCurrentTheme() {
        Scene scene = dialogStage.getScene();
        if (scene != null) {
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            
            ThemeService themeService = ThemeService.getInstance();
            if (themeService.isDarkTheme()) {
                scene.getStylesheets().add(getClass().getResource("/css/dark-theme.css").toExternalForm());
            }
        }
    }

    @FXML
    private void handleClose() {
        dialogStage.close();
    }

    @FXML
    private void refreshStatistics() {
        // Implementation would refresh the statistics data
    }

    @FXML
    private void exportReport() {
        // Implementation would export the statistics report
    }
}