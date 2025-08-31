package n.game.gameprogresstracker.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import n.game.gameprogresstracker.model.Game;
import n.game.gameprogresstracker.model.Game.GameStatus;
import n.game.gameprogresstracker.service.ThemeService;

import java.net.URL;
import java.util.ResourceBundle;

public class AddGameDialogController implements Initializable {

    @FXML private TextField titleField;
    @FXML private TextField genreField;
    @FXML private TextField platformField;
    @FXML private ComboBox<GameStatus> statusComboBox;
    @FXML private Spinner<Integer> hoursSpinner;
    @FXML private Slider progressSlider;
    @FXML private Label progressLabel;
    @FXML private Spinner<Integer> ratingSpinner;
    @FXML private TextArea notesArea;
    @FXML private CheckBox hasDLCCheckBox;

    private Stage dialogStage;
    private Game game;
    private boolean okClicked = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Настройка ComboBox статусов
        statusComboBox.getItems().addAll(GameStatus.values());
        statusComboBox.setConverter(new StringConverter<GameStatus>() {
            @Override
            public String toString(GameStatus status) {
                return status != null ? status.getDisplayName() : "";
            }

            @Override
            public GameStatus fromString(String string) {
                return null;
            }
        });
        statusComboBox.setValue(GameStatus.NOT_STARTED);

        // Настройка спиннеров
        hoursSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 9999, 0));
        ratingSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10, 0));

        // Настройка слайдера прогресса
        progressSlider.setMin(0);
        progressSlider.setMax(100);
        progressSlider.setValue(0);
        progressSlider.setMajorTickUnit(25);
        progressSlider.setMinorTickCount(5);
        progressSlider.setShowTickLabels(true);
        progressSlider.setShowTickMarks(true);

        // Обновление лейбла прогресса
        progressSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            int progress = newVal.intValue();
            progressLabel.setText(progress + "%");

            // Автоматическое обновление статуса
            if (progress == 100) {
                statusComboBox.setValue(GameStatus.COMPLETED);
            } else if (progress > 0 && statusComboBox.getValue() == GameStatus.NOT_STARTED) {
                statusComboBox.setValue(GameStatus.IN_PROGRESS);
            }
        });

        progressLabel.setText("0%");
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

    public void setGame(Game game) {
        this.game = game;

        if (game != null) {
            titleField.setText(game.getTitle());
            genreField.setText(game.getGenre());
            platformField.setText(game.getPlatform());
            statusComboBox.setValue(game.getStatus());
            hoursSpinner.getValueFactory().setValue(game.getHoursPlayed());
            progressSlider.setValue(game.getCompletionPercentage());
            ratingSpinner.getValueFactory().setValue(game.getRating());
            notesArea.setText(game.getNotes());
            hasDLCCheckBox.setSelected(game.isHasDLC());
        }
    }

    public Game getGame() {
        if (game == null) {
            game = new Game();
        }

        game.setTitle(titleField.getText());
        game.setGenre(genreField.getText());
        game.setPlatform(platformField.getText());
        game.setStatus(statusComboBox.getValue());
        game.setHoursPlayed(hoursSpinner.getValue());
        game.setCompletionPercentage((int) progressSlider.getValue());
        game.setRating(ratingSpinner.getValue());
        game.setNotes(notesArea.getText());
        game.setHasDLC(hasDLCCheckBox.isSelected());

        return game;
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (titleField.getText() == null || titleField.getText().trim().isEmpty()) {
            errorMessage += "Введите название игры!\n";
        }

        if (statusComboBox.getValue() == null) {
            errorMessage += "Выберите статус игры!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Ошибка ввода");
            alert.setHeaderText("Пожалуйста, исправьте ошибки:");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
}