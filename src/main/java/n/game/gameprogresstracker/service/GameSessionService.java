package n.game.gameprogresstracker.service;

import n.game.gameprogresstracker.model.Game;
import n.game.gameprogresstracker.model.GameSession;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class GameSessionService {
    private final Map<Long, GameSession> activeSessions;
    private final Map<Long, ScheduledFuture<?>> sessionTimers;
    private final ScheduledExecutorService scheduler;
    private final GameService gameService;

    public GameSessionService() {
        this.activeSessions = new HashMap<>();
        this.sessionTimers = new HashMap<>();
        this.scheduler = Executors.newScheduledThreadPool(2);
        this.gameService = new GameService();
    }

    public GameSession startSession(Long gameId) {
        if (activeSessions.containsKey(gameId)) {
            endSession(gameId);
        }

        GameSession session = new GameSession(gameId);
        activeSessions.put(gameId, session);

        ScheduledFuture<?> timer = scheduler.scheduleAtFixedRate(
                () -> updateGameHours(gameId), 1, 1, TimeUnit.MINUTES);
        sessionTimers.put(gameId, timer);

        return session;
    }

    public void endSession(Long gameId) {
        GameSession session = activeSessions.remove(gameId);
        if (session != null) {
            session.endSession();
            
            ScheduledFuture<?> timer = sessionTimers.remove(gameId);
            if (timer != null) {
                timer.cancel(false);
            }
        }
    }

    public GameSession getActiveSession(Long gameId) {
        return activeSessions.get(gameId);
    }

    public boolean hasActiveSession(Long gameId) {
        return activeSessions.containsKey(gameId);
    }

    private void updateGameHours(Long gameId) {
        GameSession session = activeSessions.get(gameId);
        if (session != null) {
            int minutesPlayed = (int) session.getMinutesPlayed();
            int hoursPlayed = minutesPlayed / 60;
            
            // Здесь можно обновить время в базе данных
        }
    }

    public void shutdown() {
        sessionTimers.values().forEach(timer -> timer.cancel(false));
        scheduler.shutdown();
        activeSessions.clear();
        sessionTimers.clear();
    }
}