package n.game.gameprogresstracker.service;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.CompletableFuture;

public class ImageService {
    private static final String COVERS_DIR = "covers";
    private final OkHttpClient httpClient;

    public ImageService() {
        this.httpClient = new OkHttpClient();
        createCoversDirectory();
    }

    /**
     * Скачивание обложки игры по URL
     */
    public CompletableFuture<String> downloadGameCover(String imageUrl, Long gameId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Request request = new Request.Builder()
                        .url(imageUrl)
                        .build();

                try (Response response = httpClient.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        throw new RuntimeException("Ошибка скачивания изображения: " + response.code());
                    }

                    String extension = getImageExtension(imageUrl);
                    String fileName = "game_" + gameId + extension;
                    Path coverPath = Paths.get(COVERS_DIR, fileName);

                    try (InputStream inputStream = response.body().byteStream()) {
                        Files.copy(inputStream, coverPath, StandardCopyOption.REPLACE_EXISTING);
                    }

                    return coverPath.toString();
                }
            } catch (IOException e) {
                throw new RuntimeException("Ошибка сохранения обложки", e);
            }
        });
    }

    /**
     * Сохранение локального файла обложки
     */
    public String saveLocalCover(File sourceFile, Long gameId) throws IOException {
        String extension = getFileExtension(sourceFile.getName());
        String fileName = "game_" + gameId + extension;
        Path targetPath = Paths.get(COVERS_DIR, fileName);

        Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        return targetPath.toString();
    }

    /**
     * Удаление обложки игры
     */
    public void deleteCover(String coverPath) {
        try {
            Path path = Paths.get(coverPath);
            if (Files.exists(path)) {
                Files.delete(path);
            }
        } catch (IOException e) {
            System.err.println("Ошибка удаления обложки: " + e.getMessage());
        }
    }

    private String getImageExtension(String url) {
        if (url.toLowerCase().contains(".png")) return ".png";
        if (url.toLowerCase().contains(".gif")) return ".gif";
        return ".jpg"; // по умолчанию
    }

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot) : ".jpg";
    }

    private void createCoversDirectory() {
        try {
            Path coversDir = Paths.get(COVERS_DIR);
            if (!Files.exists(coversDir)) {
                Files.createDirectories(coversDir);
            }
        } catch (IOException e) {
            System.err.println("Не удалось создать папку для обложек: " + e.getMessage());
        }
    }
}