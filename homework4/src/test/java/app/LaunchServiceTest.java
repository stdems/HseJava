package app;

import cache.CacheManager;
import cache.FileStorage;
import client.HttpClient;
import model.Launch;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import parser.FilterBuilder;
import parser.LaunchParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LaunchServiceTest {
    private static final String TEST_CACHE_DIR = "test_cache_service/";

    private LaunchService launchService;
    private FileStorage storage;

    @BeforeEach
    void setUp() {
        storage = new FileStorage(TEST_CACHE_DIR);
        CacheManager cache = new CacheManager(storage);
        LaunchParser parser = new LaunchParser();
        FilterBuilder builder = new FilterBuilder();

        HttpClient fakeClient = new HttpClient() {
            @Override
            public String get(String url) {
                if (url.contains("latest")) {
                    return loadJson("one_launch.json");
                }
                return loadJson("many_launches.json");
            }

            @Override
            public String post(String url, String jsonBody) {
                return "{\"docs\":" + loadJson("many_launches.json") + ",\"totalDocs\":3}";
            }
        };

        launchService = new LaunchService(fakeClient, parser, builder, cache);
    }

    @AfterEach
    void tearDown() {
        storage.deleteAll();
    }

    @Test
    void getAllLaunchesReturnsList() {
        List<Launch> launches = launchService.getAllLaunches();
        assertNotNull(launches);
        assertEquals(3, launches.size());
    }

    @Test
    void getLatestReturnsLaunch() {
        Launch launch = launchService.getLatest();
        assertNotNull(launch);
        assertEquals("FalconSat", launch.getName());
    }

    @Test
    void queryByDateReturnsList() {
        List<Launch> launches = launchService.queryByDate("2006-01-01", "2009-12-31");
        assertNotNull(launches);
        assertFalse(launches.isEmpty());
    }

    @Test
    void queryBySuccessFiltersCorrectly() {
        List<Launch> launches = launchService.queryBySuccess(true);
        assertNotNull(launches);
        assertFalse(launches.isEmpty());
    }

    private String loadJson(String fileName) {
        try (InputStream is = getClass().getResourceAsStream("/json/" + fileName)) {
            if (is == null) return null;
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return null;
        }
    }
}
