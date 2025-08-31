package n.game.gameprogresstracker.service;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class GameBackupService {
    private static final String BACKUP_DIR = "backups";
    private static final String DB_FILE = "gametracker.db";

    private final ScheduledExecutorService scheduler;
    private final ExportImportService exportService;

    public GameBackupService() {
        this.scheduler = Executors.newScheduledThreadPool(1);
        this.exportService = new ExportImportService();
        createBackupDirectory();
    }

    /**
     * Создание резервной копии базы данных
     */
    public void createBackup() throws IOException {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));

        Path backupPath = Paths.get(BACKUP_DIR, "gametracker_backup_" + timestamp + ".db");
        Path sourcePath = Paths.get(DB_FILE);

        if (Files.exists(sourcePath)) {
            Files.copy(sourcePath, backupPath, StandardCopyOption.REPLACE_EXISTING);
        }

        // Также создаем JSON бэкап
        Path jsonBackupPath = Paths.get(BACKUP_DIR, "gametracker_backup_" + timestamp + ".json");
        exportService.exportToJson(jsonBackupPath.toFile());
    }

    /**
     * Восстановление из резервной копии
     */
    public void restoreFromBackup(Path backupFile) throws IOException {
        Path targetPath = Paths.get(DB_FILE);
        Files.copy(backupFile, targetPath, StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * Запуск автоматического резервного копирования
     */
    public void startAutoBackup(int intervalHours) {
        scheduler.scheduleAtFixedRate(() -> {
            try {
                createBackup();
                cleanOldBackups();
            } catch (IOException e) {
                System.err.println("Ошибка автоматического резервного копирования: " + e.getMessage());
            }
        }, intervalHours, intervalHours, TimeUnit.HOURS);
    }

    /**
     * Очистка старых резервных копий (старше 30 дней)
     */
    private void cleanOldBackups() throws IOException {
        Path backupDir = Paths.get(BACKUP_DIR);
        if (!Files.exists(backupDir)) return;

        long thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000);

        Files.walk(backupDir)
                .filter(Files::isRegularFile)
                .filter(path -> {
                    try {
                        return Files.getLastModifiedTime(path).toMillis() < thirtyDaysAgo;
                    } catch (IOException e) {
                        return false;
                    }
                })
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        System.err.println("Не удалось удалить старый бэкап: " + path);
                    }
                });
    }

    private void createBackupDirectory() {
        try {
            Path backupDir = Paths.get(BACKUP_DIR);
            if (!Files.exists(backupDir)) {
                Files.createDirectories(backupDir);
            }
        } catch (IOException e) {
            System.err.println("Не удалось создать папку для резервных копий: " + e.getMessage());
        }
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