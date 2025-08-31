package n.game.gameprogresstracker.model;

import java.time.LocalDateTime;
import java.time.Duration;

public class GameSession {
    private Long id;
    private Long gameId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String notes;

    public GameSession() {}

    public GameSession(Long gameId) {
        this.gameId = gameId;
        this.startTime = LocalDateTime.now();
    }

    public void endSession() {
        this.endTime = LocalDateTime.now();
    }

    public Duration getDuration() {
        if (endTime != null) {
            return Duration.between(startTime, endTime);
        }
        return Duration.between(startTime, LocalDateTime.now());
    }

    public long getMinutesPlayed() {
        return getDuration().toMinutes();
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}