package cache;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

public class FileStorageTest {
    private static final String TEST_CACHE_DIR = "test_cache/";
    private FileStorage storage;

    @BeforeEach
    void setUp() {
        storage = new FileStorage(TEST_CACHE_DIR);
    }

    @AfterEach
    void tearDown() {
        storage.deleteAll();
    }

    @Test
    void writeAndReadReturnsOriginalContent() throws IOException {
        storage.write("test.json", "hello world");
        String result = storage.read("test.json");
        assertEquals("hello world", result);
    }

    @Test
    void readThrowsWhenFileNotFound() {
        assertThrows(IOException.class, () -> storage.read("nonexistent_xyz.json"));
    }

    @Test
    void overwriteReplacesContent() throws IOException {
        storage.write("test.json", "first");
        storage.write("test.json", "second");
        String result = storage.read("test.json");
        assertEquals("second", result);
    }

    @Test
    void existsReturnsFalseForMissingFile() {
        assertFalse(storage.exists("missing_xyz.json"));
    }

    @Test
    void deleteAllClearsCacheDirectory() throws IOException {
        storage.write("test.json", "data");
        assertTrue(storage.exists("test.json"));
        storage.deleteAll();
        assertFalse(storage.exists("test.json"));
    }
}
