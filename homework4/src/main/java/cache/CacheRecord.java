package cache;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class CacheRecord {
    private final CacheEntry meta;

    public CacheRecord(CacheEntry meta) {
        this.meta = meta;
    }

    public boolean isValid(long ttlMillis) {
        LocalDateTime savedAt = LocalDateTime.parse(meta.getSavedAt());
        long elapsed = ChronoUnit.MILLIS.between(savedAt, LocalDateTime.now());
        return elapsed < ttlMillis;
    }
}
