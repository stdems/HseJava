package cache;

import com.google.gson.Gson;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Optional;

public class CacheManager {
    private static final long TTL_MILLIS = 5 * 60 * 1000L;
    private static final String META_FILE = "cache_meta.json";
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final FileStorage storage;
    private final Gson gson = new Gson();
    private CacheMeta meta;

    public CacheManager(FileStorage storage) {
        this.storage = storage;
        this.meta = loadMeta();
    }

    private CacheMeta loadMeta() {
        try {
            if (storage.exists(META_FILE)) {
                String json = storage.read(META_FILE);
                CacheMeta loaded = gson.fromJson(json, CacheMeta.class);
                if (loaded != null) {
                    if (loaded.getEntries() == null) {
                        loaded.setEntries(new HashMap<>());
                    }
                    return loaded;
                }
            }
        } catch (IOException e) {
        }
        return new CacheMeta();
    }

    private void saveMeta() {
        try {
            storage.write(META_FILE, gson.toJson(meta));
        } catch (IOException e) {
            System.out.println("Warning: could not save cache metadata: " + e.getMessage());
        }
    }

    private String toFileName(String key) {
        return key + ".json";
    }
    public Optional<String> get(String key) {
        String fileName = toFileName(key);
        if (!storage.exists(fileName) || !isValid(key)) {
            return Optional.empty();
        }
        try {
            return Optional.of(storage.read(fileName));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    public Optional<String> getStale(String key) {
        String fileName = toFileName(key);
        if (!storage.exists(fileName)) {
            return Optional.empty();
        }
        try {
            return Optional.of(storage.read(fileName));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    public String getSavedAtFormatted(String key) {
        CacheEntry entry = meta.getEntries().get(key);
        if (entry == null) return "неизвестно";
        try {
            LocalDateTime dt = LocalDateTime.parse(entry.getSavedAt());
            return dt.format(DISPLAY_FORMAT);
        } catch (Exception e) {
            return entry.getSavedAt();
        }
    }

    public void save(String key, String data) {
        try {
            storage.write(toFileName(key), data);
            CacheEntry entry = new CacheEntry(LocalDateTime.now().toString(), toFileName(key));
            meta.getEntries().put(key, entry);
            saveMeta();
        } catch (IOException e) {
            System.out.println("[!] Не удалось сохранить кеш (" + toFileName(key) + "): " + e.getMessage());
        }
    }

    public boolean isValid(String key) {
        CacheEntry entry = meta.getEntries().get(key);
        if (entry == null) return false;
        return new CacheRecord(entry).isValid(TTL_MILLIS);
    }

    public void clearAll() {
        storage.deleteAll();
        meta = new CacheMeta();
    }

    CacheMeta getCacheMeta() {
        return meta;
    }
}
