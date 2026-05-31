package model;

import com.google.gson.Gson;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class LaunchParseTest {
    private Gson gson;

    @BeforeEach
    void setUp() {
        gson = new Gson();
    }

    @Test
    void parseListReturnsCorrectSize() throws Exception {
        String json = loadJson("many_launches.json");
        Launch[] launches = gson.fromJson(json, Launch[].class);
        assertEquals(3, launches.length);
    }

    @Test
    void parseListMapsFlightNumberCorrectly() throws Exception {
        String json = loadJson("many_launches.json");
        Launch[] launches = gson.fromJson(json, Launch[].class);
        assertEquals(1, launches[0].getFlightNumber());
    }

    @Test
    void parseSingleReturnsCorrectName() throws Exception {
        String json = loadJson("one_launch.json");
        Launch launch = gson.fromJson(json, Launch.class);
        assertEquals("FalconSat", launch.getName());
    }

    @Test
    void parseHandlesNullSuccessField() throws Exception {
        String json = loadJson("null_fields.json");
        Launch launch = gson.fromJson(json, Launch.class);
        assertNull(launch.getSuccess());
    }

    @Test
    void parseHandlesNullDetailsField() throws Exception {
        String json = loadJson("null_fields.json");
        Launch launch = gson.fromJson(json, Launch.class);
        assertNull(launch.getDetails());
    }

    @Test
    void parseDeserializesNestedFailures() throws Exception {
        String json = loadJson("with_nested.json");
        Launch launch = gson.fromJson(json, Launch.class);
        assertEquals(2, launch.getFailures().size());
    }

    @Test
    void parseDeserializesNestedCores() throws Exception {
        String json = loadJson("with_nested.json");
        Launch launch = gson.fromJson(json, Launch.class);
        assertEquals(2, launch.getCores().size());
    }

    private String loadJson(String fileName) throws Exception {
        try (InputStream is = getClass().getResourceAsStream("/json/" + fileName)) {
            assert is != null : "Resource not found: " + fileName;
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
