package n.game.gameprogresstracker.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Game {
    private Long id;
    private String title;
    private String genre;
    private String platform;
    private GameStatus status;
    private LocalDateTime dateAdded;
    private LocalDateTime dateStarted;
    private LocalDateTime dateCompleted;
    private int hoursPlayed;
    private int rating; // 1-10
    private String notes;
    private String coverImagePath;
    private boolean hasDLC;
    private int completionPercentage;

    public enum GameStatus {
        NOT_STARTED("Не начата"),
        IN_PROGRESS("В процессе"),
        COMPLETED("Завершена"),
        ON_HOLD("Приостановлена"),
        DROPPED("Заброшена");

        private final String displayName;

        GameStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    // Конструкторы
    public Game() {
        this.dateAdded = LocalDateTime.now();
        this.status = GameStatus.NOT_STARTED;
        this.completionPercentage = 0;
    }

    public Game(String title, String genre, String platform) {
        this();
        this.title = title;
        this.genre = genre;
        this.platform = platform;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public GameStatus getStatus() { return status; }
    public void setStatus(GameStatus status) {
        this.status = status;
        if (status == GameStatus.IN_PROGRESS && dateStarted == null) {
            this.dateStarted = LocalDateTime.now();
        } else if (status == GameStatus.COMPLETED && dateCompleted == null) {
            this.dateCompleted = LocalDateTime.now();
            this.completionPercentage = 100;
        }
    }

    public LocalDateTime getDateAdded() { return dateAdded; }
    public void setDateAdded(LocalDateTime dateAdded) { this.dateAdded = dateAdded; }

    public LocalDateTime getDateStarted() { return dateStarted; }
    public void setDateStarted(LocalDateTime dateStarted) { this.dateStarted = dateStarted; }

    public LocalDateTime getDateCompleted() { return dateCompleted; }
    public void setDateCompleted(LocalDateTime dateCompleted) { this.dateCompleted = dateCompleted; }

    public int getHoursPlayed() { return hoursPlayed; }
    public void setHoursPlayed(int hoursPlayed) { this.hoursPlayed = hoursPlayed; }

    public int getRating() { return rating; }
    public void setRating(int rating) {
        if (rating >= 1 && rating <= 10) {
            this.rating = rating;
        }
    }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCoverImagePath() { return coverImagePath; }
    public void setCoverImagePath(String coverImagePath) { this.coverImagePath = coverImagePath; }

    public boolean isHasDLC() { return hasDLC; }
    public void setHasDLC(boolean hasDLC) { this.hasDLC = hasDLC; }

    public int getCompletionPercentage() { return completionPercentage; }
    public void setCompletionPercentage(int completionPercentage) {
        if (completionPercentage >= 0 && completionPercentage <= 100) {
            this.completionPercentage = completionPercentage;
        }
    }

    // Вспомогательные методы
    public boolean isCompleted() {
        return status == GameStatus.COMPLETED;
    }

    public boolean isInProgress() {
        return status == GameStatus.IN_PROGRESS;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Game game = (Game) o;
        return Objects.equals(id, game.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return title + " (" + status.getDisplayName() + ")";
    }
}