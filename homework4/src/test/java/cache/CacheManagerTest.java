package cache;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

public class CacheManagerTest {
    private static final String TEST_CACHE_DIR = "test_cache_manager/";
    private FileStorage storage;
    private CacheManager cache;

    @BeforeEach
    void setUp() {
        storage = new FileStorage(TEST_CACHE_DIR);
        cache = new CacheManager(storage);
    }

    @AfterEach
    void tearDown() {
        storage.deleteAll();
    }

    @Test
    void getReturnsEmptyWhenNoCacheExists() {
        Optional<String> result = cache.get("nonexistent");
        assertFalse(result.isPresent());
    }

    @Test
    void saveAndGetReturnsCachedData() {
        cache.save("key1", "some data");
        Optional<String> result = cache.get("key1");
        assertTrue(result.isPresent());
        assertEquals("some data", result.get());
    }

    @Test
    void isValidReturnsTrueWithinTtl() {
        cache.save("key2", "data");
        assertTrue(cache.isValid("key2"));
    }

    @Test
    void isValidReturnsFalseAfterTtlExpired() {
        String expiredTime = LocalDateTime.now().minusMinutes(10).toString();
        CacheEntry expiredEntry = new CacheEntry(expiredTime, "key3.json");
        cache.getCacheMeta().getEntries().put("key3", expiredEntry);
        assertFalse(cache.isValid("key3"));
    }

    @Test
    void clearAllRemovesAllEntries() {
        cache.save("key4", "data1");
        cache.save("key5", "data2");
        cache.clearAll();
        assertFalse(cache.get("key4").isPresent());
        assertFalse(cache.get("key5").isPresent());
    }
}
