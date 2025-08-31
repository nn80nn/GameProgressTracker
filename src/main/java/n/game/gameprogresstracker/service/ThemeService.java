package n.game.gameprogresstracker.service;

import java.util.prefs.Preferences;

public class ThemeService {
    private static ThemeService instance;
    private static final String THEME_PREFERENCE_KEY = "isDarkTheme";
    private final Preferences preferences;
    private boolean isDarkTheme;

    private ThemeService() {
        preferences = Preferences.userNodeForPackage(ThemeService.class);
        isDarkTheme = preferences.getBoolean(THEME_PREFERENCE_KEY, false);
    }

    public static ThemeService getInstance() {
        if (instance == null) {
            instance = new ThemeService();
        }
        return instance;
    }

    public boolean isDarkTheme() {
        return isDarkTheme;
    }

    public void toggleTheme() {
        isDarkTheme = !isDarkTheme;
        saveThemePreference();
    }

    public void setDarkTheme(boolean darkTheme) {
        this.isDarkTheme = darkTheme;
        saveThemePreference();
    }

    private void saveThemePreference() {
        preferences.putBoolean(THEME_PREFERENCE_KEY, isDarkTheme);
    }
}