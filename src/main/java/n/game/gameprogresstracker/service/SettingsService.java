package n.game.gameprogresstracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class SettingsService {
    private static final String SETTINGS_FILE = "settings.json";
    private static SettingsService instance;

    private final ObjectMapper objectMapper;
    private AppSettings settings;

    private SettingsService() {
        this.objectMapper = new ObjectMapper();
        loadSettings();
    }

    public static SettingsService getInstance() {
        if (instance == null) {
            instance = new SettingsService();
        }
        return instance;
    }

    public AppSettings getSettings() {
        return settings;
    }

    public void saveSettings() {
        try (FileWriter writer = new FileWriter(SETTINGS_FILE)) {
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(writer, settings);
        } catch (IOException e) {
            System.err.println("Ошибка сохранения настроек: " + e.getMessage());
        }
    }

    private void loadSettings() {
        Path settingsPath = Paths.get(SETTINGS_FILE);

        if (Files.exists(settingsPath)) {
            try (FileReader reader = new FileReader(SETTINGS_FILE)) {
                settings = objectMapper.readValue(reader, AppSettings.class);
            } catch (IOException e) {
                System.err.println("Ошибка загрузки настроек, используются значения по умолчанию: " + e.getMessage());
                settings = new AppSettings();
            }
        } else {
            settings = new AppSettings();
        }
    }

    public static class AppSettings {
        private String steamApiKey = "";
        private boolean autoBackup = true;
        private int backupIntervalHours = 24;
        private boolean showNotifications = true;
        private String theme = "light";
        private boolean minimizeToTray = false;
        private String defaultGenre = "";
        private String defaultPlatform = "PC";

        // Конструктор по умолчанию
        public AppSettings() {}

        // Геттеры и сеттеры
        public String getSteamApiKey() { return steamApiKey; }
        public void setSteamApiKey(String steamApiKey) { this.steamApiKey = steamApiKey; }

        public boolean isAutoBackup() { return autoBackup; }
        public void setAutoBackup(boolean autoBackup) { this.autoBackup = autoBackup; }

        public int getBackupIntervalHours() { return backupIntervalHours; }
        public void setBackupIntervalHours(int backupIntervalHours) { this.backupIntervalHours = backupIntervalHours; }

        public boolean isShowNotifications() { return showNotifications; }
        public void setShowNotifications(boolean showNotifications) { this.showNotifications = showNotifications; }

        public String getTheme() { return theme; }
        public void setTheme(String theme) { this.theme = theme; }

        public boolean isMinimizeToTray() { return minimizeToTray; }
        public void setMinimizeToTray(boolean minimizeToTray) { this.minimizeToTray = minimizeToTray; }

        public String getDefaultGenre() { return defaultGenre; }
        public void setDefaultGenre(String defaultGenre) { this.defaultGenre = defaultGenre; }

        public String getDefaultPlatform() { return defaultPlatform; }
        public void setDefaultPlatform(String defaultPlatform) { this.defaultPlatform = defaultPlatform; }
    }
}