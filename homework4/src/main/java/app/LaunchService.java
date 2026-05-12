package app;

import cache.CacheManager;
import client.HttpClient;
import client.QueryResponse;
import com.google.gson.Gson;
import model.Launch;
import parser.FilterBuilder;
import parser.LaunchParser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LaunchService {
    private static final String BASE_URL = "https://api.spacexdata.com";
    private static final String CACHE_ALL = "launches_all";
    private static final String CACHE_LATEST = "launches_latest";
    private static final String CACHE_SUCCESS = "query_success_true";
    private static final String CACHE_FAILED = "query_success_false";
    private final HttpClient client;
    private final LaunchParser parser;
    private final FilterBuilder builder;
    private final CacheManager cache;
    private final Gson gson = new Gson();

    public LaunchService(HttpClient client, LaunchParser parser, FilterBuilder builder, CacheManager cache) {
        this.client = client;
        this.parser = parser;
        this.builder = builder;
        this.cache = cache;
    }

    public List<Launch> getAllLaunches() {
        try {
            Optional<String> cached = cache.get(CACHE_ALL);
            if (cached.isPresent()) return parser.parseList(cached.get());
            String json = client.get(BASE_URL + "/v5/launches");
            cache.save(CACHE_ALL, json);
            return parser.parseList(json);
        } catch (IOException e) {
            Optional<String> stale = cache.getStale(CACHE_ALL);
            if (stale.isPresent()) {
                System.out.println("[!] Сервер недоступен. Показаны данные из кеша (сохранены "
                        + cache.getSavedAtFormatted(CACHE_ALL) + ")");
                return parser.parseList(stale.get());
            }
            System.out.println("[!] Сервер недоступен.");
            return new ArrayList<>();
        }
    }

    public Launch getLatest() {
        try {
            Optional<String> cached = cache.get(CACHE_LATEST);
            if (cached.isPresent()) return parser.parseSingle(cached.get());
            String json = client.get(BASE_URL + "/v5/launches/latest");
            cache.save(CACHE_LATEST, json);
            return parser.parseSingle(json);
        } catch (IOException e) {
            Optional<String> stale = cache.getStale(CACHE_LATEST);
            if (stale.isPresent()) {
                System.out.println("[!] Сервер недоступен. Показаны данные из кеша (сохранены "
                        + cache.getSavedAtFormatted(CACHE_LATEST) + ")");
                return parser.parseSingle(stale.get());
            }
            System.out.println("[!] Сервер недоступен.");
            return null;
        }
    }

    public List<Launch> queryByDate(String from, String to) {
        String key = "query_" + from + "_" + to;
        try {
            Optional<String> cached = cache.get(key);
            if (cached.isPresent()) return parseDocs(cached.get());
            String body = builder.buildDateFilter(from, to);
            String json = client.post(BASE_URL + "/v5/launches/query", body);
            cache.save(key, json);
            return parseDocs(json);
        } catch (IOException e) {
            Optional<String> stale = cache.getStale(key);
            if (stale.isPresent()) {
                System.out.println("[!] Сервер недоступен. Показаны данные из кеша (сохранены "
                        + cache.getSavedAtFormatted(key) + ")");
                return parseDocs(stale.get());
            }
            System.out.println("[!] Сервер недоступен.");
            return new ArrayList<>();
        }
    }

    public List<Launch> queryBySuccess(boolean success) {
        String key = success ? CACHE_SUCCESS : CACHE_FAILED;
        try {
            Optional<String> cached = cache.get(key);
            if (cached.isPresent()) return parseDocs(cached.get());
            String body = builder.buildSuccessFilter(success);
            String json = client.post(BASE_URL + "/v5/launches/query", body);
            cache.save(key, json);
            return parseDocs(json);
        } catch (IOException e) {
            Optional<String> stale = cache.getStale(key);
            if (stale.isPresent()) {
                System.out.println("[!] Сервер недоступен. Показаны данные из кеша (сохранены "
                        + cache.getSavedAtFormatted(key) + ")");
                return parseDocs(stale.get());
            }
            System.out.println("[!] Сервер недоступен.");
            return new ArrayList<>();
        }
    }

    public void clearCache() {
        cache.clearAll();
    }

    private List<Launch> parseDocs(String json) {
        QueryResponse response = gson.fromJson(json, QueryResponse.class);
        return response.getDocs() != null ? response.getDocs() : new ArrayList<>();
    }
}
