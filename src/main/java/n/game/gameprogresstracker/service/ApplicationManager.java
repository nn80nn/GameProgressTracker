package n.game.gameprogresstracker.service;

import javafx.application.Platform;

public class ApplicationManager {
    private static ApplicationManager instance;

    private GameBackupService backupService;
    private GameNotificationService notificationService;
    private GameSessionService sessionService;
    private SettingsService settingsService;

    private ApplicationManager() {
        initialize();
    }

    public static ApplicationManager getInstance() {
        if (instance == null) {
            instance = new ApplicationManager();
        }
        return instance;
    }

    private void initialize() {
        settingsService = SettingsService.getInstance();
        backupService = new GameBackupService();
        notificationService = new GameNotificationService();
        sessionService = new GameSessionService();

        // Запуск сервисов
        if (settingsService.getSettings().isAutoBackup()) {
            backupService.startAutoBackup(settingsService.getSettings().getBackupIntervalHours());
        }

        if (settingsService.getSettings().isShowNotifications()) {
            notificationService.startNotifications();
        }

        // Graceful shutdown
        Runtime.getRuntime().addShutdownHook(new Thread(this::shutdown));
    }

    public GameBackupService getBackupService() { return backupService; }
    public GameNotificationService getNotificationService() { return notificationService; }
    public GameSessionService getSessionService() { return sessionService; }
    public SettingsService getSettingsService() { return settingsService; }

    public void shutdown() {
        Platform.runLater(() -> {
            if (backupService != null) {
                backupService.shutdown();
            }
            if (notificationService != null) {
                notificationService.shutdown();
            }
            if (sessionService != null) {
                sessionService.shutdown();
            }
            if (settingsService != null) {
                settingsService.saveSettings();
            }
        });
    }
}