package n.game.gameprogresstracker.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.StringConverter;

import n.game.gameprogresstracker.model.Game;
import n.game.gameprogresstracker.model.Game.GameStatus;
import n.game.gameprogresstracker.service.GameService;
import n.game.gameprogresstracker.service.ThemeService;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class MainWindowController implements Initializable {

    @FXML private TableView<Game> gamesTable;
    @FXML private TableColumn<Game, String> titleColumn;
    @FXML private TableColumn<Game, String> genreColumn;
    @FXML private TableColumn<Game, String> platformColumn;
    @FXML private TableColumn<Game, String> statusColumn;
    @FXML private TableColumn<Game, Integer> hoursColumn;
    @FXML private TableColumn<Game, Integer> progressColumn;
    @FXML private TableColumn<Game, Integer> ratingColumn;
    @FXML private TableColumn<Game, String> dateAddedColumn;

    @FXML private ComboBox<GameStatus> statusFilter;
    @FXML private TextField searchField;
    @FXML private Label totalGamesLabel;
    @FXML private Label completedGamesLabel;
    @FXML private Label totalHoursLabel;
    @FXML private Label averageRatingLabel;

    private GameService gameService;
    private ThemeService themeService;
    private ObservableList<Game> gamesList;
    private ObservableList<Game> filteredGamesList;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        gameService = new GameService();
        themeService = ThemeService.getInstance();
        gamesList = FXCollections.observableArrayList();
        filteredGamesList = FXCollections.observableArrayList();

        setupTableColumns();
        setupFilters();
        loadGames();
        updateStatistics();
    }

    private void setupTableColumns() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        genreColumn.setCellValueFactory(new PropertyValueFactory<>("genre"));
        platformColumn.setCellValueFactory(new PropertyValueFactory<>("platform"));
        hoursColumn.setCellValueFactory(new PropertyValueFactory<>("hoursPlayed"));
        ratingColumn.setCellValueFactory(new PropertyValueFactory<>("rating"));

        // Статус с русскими названиями
        statusColumn.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus().getDisplayName()));

        // Прогресс с процентами
        progressColumn.setCellValueFactory(new PropertyValueFactory<>("completionPercentage"));
        progressColumn.setCellFactory(col -> new TableCell<Game, Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item + "%");
                }
            }
        });

        // Дата добавления
        dateAddedColumn.setCellValueFactory(cellData -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            return new SimpleStringProperty(
                    cellData.getValue().getDateAdded().format(formatter));
        });

        gamesTable.setItems(filteredGamesList);

        // Контекстное меню
        ContextMenu contextMenu = new ContextMenu();
        MenuItem editItem = new MenuItem("Редактировать");
        MenuItem deleteItem = new MenuItem("Удалить");
        MenuItem startSessionItem = new MenuItem("Начать сессию");

        editItem.setOnAction(e -> editSelectedGame());
        deleteItem.setOnAction(e -> deleteSelectedGame());
        startSessionItem.setOnAction(e -> startGameSession());

        contextMenu.getItems().addAll(editItem, deleteItem, new SeparatorMenuItem(), startSessionItem);
        gamesTable.setContextMenu(contextMenu);
    }

    private void setupFilters() {
        // Фильтр по статусу
        statusFilter.getItems().add(null); // "Все статусы"
        statusFilter.getItems().addAll(GameStatus.values());
        statusFilter.setConverter(new StringConverter<GameStatus>() {
            @Override
            public String toString(GameStatus status) {
                return status == null ? "Все статусы" : status.getDisplayName();
            }

            @Override
            public GameStatus fromString(String string) {
                return null; // Не используется
            }
        });

        statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> applyFilters());

        // Поиск по названию
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
    }

    private void applyFilters() {
        List<Game> filtered = gamesList.stream()
                .filter(game -> {
                    // Фильтр по статусу
                    GameStatus selectedStatus = statusFilter.getValue();
                    if (selectedStatus != null && game.getStatus() != selectedStatus) {
                        return false;
                    }

                    // Поиск по названию
                    String searchText = searchField.getText();
                    if (searchText != null && !searchText.isEmpty()) {
                        return game.getTitle().toLowerCase()
                                .contains(searchText.toLowerCase());
                    }

                    return true;
                })
                .collect(Collectors.toList());

        filteredGamesList.setAll(filtered);
    }

    private void loadGames() {
        List<Game> games = gameService.getAllGames();
        gamesList.setAll(games);
        filteredGamesList.setAll(games);
    }

    private void updateStatistics() {
        GameService.GameStatistics stats = gameService.getStatistics();
        totalGamesLabel.setText(String.valueOf(stats.getTotalGames()));
        completedGamesLabel.setText(String.format("%d (%.1f%%)",
                stats.getCompletedGames(), stats.getCompletionRate()));
        totalHoursLabel.setText(String.valueOf(stats.getTotalHoursPlayed()));
        averageRatingLabel.setText(String.format("%.1f", stats.getAverageRating()));
    }

    @FXML
    private void addNewGame() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/n/game/gameprogresstracker/AddGameDialog.fxml"));
            Scene scene = new Scene(loader.load());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Добавить игру");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(gamesTable.getScene().getWindow());
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);

            AddGameDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                Game newGame = controller.getGame();
                gameService.addGame(newGame);
                loadGames();
                updateStatistics();
            }
        } catch (IOException e) {
            showError("Ошибка открытия диалога добавления игры", e.getMessage());
        }
    }

    @FXML
    private void editSelectedGame() {
        Game selectedGame = gamesTable.getSelectionModel().getSelectedItem();
        if (selectedGame == null) {
            showAlert("Выберите игру для редактирования");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/n/game/gameprogresstracker/AddGameDialog.fxml"));
            Scene scene = new Scene(loader.load());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Редактировать игру");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(gamesTable.getScene().getWindow());
            dialogStage.setScene(scene);
            dialogStage.setResizable(false);

            AddGameDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setGame(selectedGame);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                Game updatedGame = controller.getGame();
                gameService.updateGame(updatedGame);
                loadGames();
                updateStatistics();
            }
        } catch (IOException e) {
            showError("Ошибка открытия диалога редактирования", e.getMessage());
        }
    }

    @FXML
    private void deleteSelectedGame() {
        Game selectedGame = gamesTable.getSelectionModel().getSelectedItem();
        if (selectedGame == null) {
            showAlert("Выберите игру для удаления");
            return;
        }

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Подтверждение удаления");
        confirmDialog.setHeaderText("Удалить игру?");
        confirmDialog.setContentText("Вы действительно хотите удалить игру \"" +
                selectedGame.getTitle() + "\"?");

        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            gameService.deleteGame(selectedGame.getId());
            loadGames();
            updateStatistics();
        }
    }

    @FXML
    private void startGameSession() {
        Game selectedGame = gamesTable.getSelectionModel().getSelectedItem();
        if (selectedGame == null) {
            showAlert("Выберите игру для начала сессии");
            return;
        }

        // Здесь можно открыть диалог таймера сессии
        showAlert("Функция игровых сессий будет добавлена в следующей версии");
    }

    @FXML
    private void showStatistics() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/n/game/gameprogresstracker/StatisticsDialog.fxml"));
            Scene scene = new Scene(loader.load());

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Статистика");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(gamesTable.getScene().getWindow());
            dialogStage.setScene(scene);

            StatisticsDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setStatistics(gameService.getStatistics());

            dialogStage.showAndWait();
        } catch (IOException e) {
            showError("Ошибка открытия статистики", e.getMessage());
        }
    }

    @FXML
    private void clearFilters() {
        statusFilter.setValue(null);
        searchField.clear();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Информация");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void exportData() {
        showAlert("Функция экспорта данных будет добавлена в следующей версии");
    }

    @FXML
    private void importData() {
        showAlert("Функция импорта данных будет добавлена в следующей версии");
    }

    @FXML
    private void exit() {
        javafx.application.Platform.exit();
    }

    @FXML
    private void showAbout() {
        showAlert("Game Progress Tracker v1.0.0\nПриложение для отслеживания прогресса игр");
    }

    @FXML
    private void toggleTheme() {
        themeService.toggleTheme();
        applyCurrentTheme();
    }

    private void applyCurrentTheme() {
        Scene scene = gamesTable.getScene();
        if (scene != null) {
            scene.getStylesheets().clear();
            scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
            
            if (themeService.isDarkTheme()) {
                scene.getStylesheets().add(getClass().getResource("/css/dark-theme.css").toExternalForm());
            }
        }
    }
}