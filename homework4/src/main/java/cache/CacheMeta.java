package cache;

import java.util.HashMap;
import java.util.Map;

public class CacheMeta {
    private Map<String, CacheEntry> entries = new HashMap<>();

    public CacheMeta() {}

    public Map<String, CacheEntry> getEntries() { return entries; }

    public void setEntries(Map<String, CacheEntry> entries) { this.entries = entries; }
}
