package n.game.gameprogresstracker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SteamApiService {
    private static final String STEAM_API_BASE = "https://api.steampowered.com";
    private static final String STORE_API_BASE = "https://store.steampowered.com/api";

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private String apiKey;

    public SteamApiService() {
        this.httpClient = new OkHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public CompletableFuture<List<SteamGame>> getUserLibrary(String steamId) {
        return CompletableFuture.supplyAsync(() -> {
            if (apiKey == null || apiKey.isEmpty()) {
                throw new RuntimeException("Steam API ключ не установлен");
            }

            try {
                String url = String.format("%s/IPlayerService/GetOwnedGames/v0001/" +
                                "?key=%s&steamid=%s&format=json&include_appinfo=true&include_played_free_games=true",
                        STEAM_API_BASE, apiKey, steamId);

                Request request = new Request.Builder()
                        .url(url)
                        .build();

                try (Response response = httpClient.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        throw new RuntimeException("Ошибка Steam API: " + response.code());
                    }

                    String responseBody = response.body().string();
                    return parseSteamLibrary(responseBody);
                }
            } catch (IOException e) {
                throw new RuntimeException("Ошибка запроса к Steam API", e);
            }
        });
    }

    public CompletableFuture<List<SteamGame>> searchGames(String query) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String url = String.format("%s/storesearch/?term=%s&l=russian&cc=RU",
                        STORE_API_BASE, query.replace(" ", "+"));

                Request request = new Request.Builder()
                        .url(url)
                        .build();

                try (Response response = httpClient.newCall(request).execute()) {
                    if (!response.isSuccessful()) {
                        throw new RuntimeException("Ошибка поиска Steam: " + response.code());
                    }

                    String responseBody = response.body().string();
                    return parseSearchResults(responseBody);
                }
            } catch (IOException e) {
                throw new RuntimeException("Ошибка поиска в Steam", e);
            }
        });
    }

    private List<SteamGame> parseSteamLibrary(String jsonResponse) throws IOException {
        List<SteamGame> games = new ArrayList<>();
        JsonNode rootNode = objectMapper.readTree(jsonResponse);
        JsonNode gamesNode = rootNode.path("response").path("games");

        for (JsonNode gameNode : gamesNode) {
            SteamGame game = new SteamGame();
            game.setAppId(gameNode.path("appid").asLong());
            game.setName(gameNode.path("name").asText());
            game.setPlaytimeForever(gameNode.path("playtime_forever").asInt());
            game.setIconUrl("https://media.steampowered.com/steamcommunity/public/images/apps/" +
                    game.getAppId() + "/" + gameNode.path("img_icon_url").asText() + ".jpg");
            games.add(game);
        }

        return games;
    }

    private List<SteamGame> parseSearchResults(String jsonResponse) throws IOException {
        List<SteamGame> games = new ArrayList<>();
        JsonNode rootNode = objectMapper.readTree(jsonResponse);
        JsonNode itemsNode = rootNode.path("items");

        for (JsonNode itemNode : itemsNode) {
            if ("app".equals(itemNode.path("type").asText())) {
                SteamGame game = new SteamGame();
                game.setAppId(itemNode.path("id").asLong());
                game.setName(itemNode.path("name").asText());
                game.setIconUrl(itemNode.path("tiny_image").asText());
                games.add(game);
            }
        }

        return games;
    }

    public static class SteamGame {
        private Long appId;
        private String name;
        private int playtimeForever;
        private String iconUrl;

        public SteamGame() {}

        public Long getAppId() { return appId; }
        public void setAppId(Long appId) { this.appId = appId; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public int getPlaytimeForever() { return playtimeForever; }
        public void setPlaytimeForever(int playtimeForever) { this.playtimeForever = playtimeForever; }

        public String getIconUrl() { return iconUrl; }
        public void setIconUrl(String iconUrl) { this.iconUrl = iconUrl; }

        public int getHoursPlayed() {
            return playtimeForever / 60;
        }
    }
}