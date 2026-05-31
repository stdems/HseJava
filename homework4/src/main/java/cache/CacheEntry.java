package cache;

public class CacheEntry {
    private final String savedAt;
    private final String fileName;

    public CacheEntry(String savedAt, String fileName) {
        this.savedAt = savedAt;
        this.fileName = fileName;
    }

    public String getSavedAt() { return savedAt; }
}
