package n.game.gameprogresstracker;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import n.game.gameprogresstracker.service.DatabaseService;
import n.game.gameprogresstracker.service.ThemeService;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Инициализация базы данных
        DatabaseService.getInstance().initializeDatabase();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/n/game/gameprogresstracker/MainWindow.fxml"));
        Scene scene = new Scene(loader.load(), 1200, 800);
        
        // Apply theme
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        ThemeService themeService = ThemeService.getInstance();
        if (themeService.isDarkTheme()) {
            scene.getStylesheets().add(getClass().getResource("/css/dark-theme.css").toExternalForm());
        }

        primaryStage.setTitle("Game Progress Tracker");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}