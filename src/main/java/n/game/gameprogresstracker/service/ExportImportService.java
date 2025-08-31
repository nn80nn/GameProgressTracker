package n.game.gameprogresstracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import n.game.gameprogresstracker.model.Game;

import java.io.*;
import java.util.List;

public class ExportImportService {
    private final GameService gameService;
    private final ObjectMapper objectMapper;

    public ExportImportService() {
        this.gameService = new GameService();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    /**
     * Экспорт всех игр в JSON файл
     */
    public void exportToJson(File file) throws IOException {
        List<Game> games = gameService.getAllGames();

        try (FileWriter writer = new FileWriter(file)) {
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(writer, games);
        }
    }

    /**
     * Импорт игр из JSON файла
     */
    public void importFromJson(File file) throws IOException {
        try (FileReader reader = new FileReader(file)) {
            Game[] games = objectMapper.readValue(reader, Game[].class);

            for (Game game : games) {
                // Сбрасываем ID для создания новых записей
                game.setId(null);
                gameService.addGame(game);
            }
        }
    }

    /**
     * Экспорт в CSV формат
     */
    public void exportToCsv(File file) throws IOException {
        List<Game> games = gameService.getAllGames();

        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            // Заголовки
            writer.println("Название,Жанр,Платформа,Статус,Прогресс%,Часов,Рейтинг,Дата добавления,Заметки");

            // Данные
            for (Game game : games) {
                writer.printf("\"%s\",\"%s\",\"%s\",\"%s\",%d,%d,%d,\"%s\",\"%s\"%n",
                        escapeCSV(game.getTitle()),
                        escapeCSV(game.getGenre()),
                        escapeCSV(game.getPlatform()),
                        game.getStatus().getDisplayName(),
                        game.getCompletionPercentage(),
                        game.getHoursPlayed(),
                        game.getRating(),
                        game.getDateAdded().toLocalDate().toString(),
                        escapeCSV(game.getNotes()));
            }
        }
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        return value.replace("\"", "\"\"");
    }
}