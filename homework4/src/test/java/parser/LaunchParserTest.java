package parser;

import model.Launch;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LaunchParserTest {
    private LaunchParser parser;

    @BeforeEach
    void setUp() {
        parser = new LaunchParser();
    }

    @Test
    void parseListReturnsCorrectSize() throws Exception {
        String json = loadJson("many_launches.json");
        List<Launch> list = parser.parseList(json);
        assertEquals(3, list.size());
    }

    @Test
    void parseListMapsFlightNumberCorrectly() throws Exception {
        String json = loadJson("many_launches.json");
        List<Launch> list = parser.parseList(json);
        assertEquals(1, list.get(0).getFlightNumber());
    }

    @Test
    void parseSingleReturnsCorrectName() throws Exception {
        String json = loadJson("one_launch.json");
        Launch launch = parser.parseSingle(json);
        assertEquals("FalconSat", launch.getName());
    }

    @Test
    void parseHandlesNullSuccessField() throws Exception {
        String json = loadJson("null_fields.json");
        Launch launch = parser.parseSingle(json);
        assertNull(launch.getSuccess());
    }

    @Test
    void parseHandlesNullDetailsField() throws Exception {
        String json = loadJson("null_fields.json");
        Launch launch = parser.parseSingle(json);
        assertNull(launch.getDetails());
    }

    @Test
    void parseDeserializesNestedFailures() throws Exception {
        String json = loadJson("with_nested.json");
        Launch launch = parser.parseSingle(json);
        assertEquals(2, launch.getFailures().size());
    }

    @Test
    void parseDeserializesNestedCores() throws Exception {
        String json = loadJson("with_nested.json");
        Launch launch = parser.parseSingle(json);
        assertEquals(2, launch.getCores().size());
    }

    @Test
    void parseThrowsOnInvalidJson() throws Exception {
        String json = loadJson("bad_json.json");
        assertThrows(RuntimeException.class, () -> parser.parseSingle(json));
    }

    private String loadJson(String fileName) throws Exception {
        try (InputStream is = getClass().getResourceAsStream("/json/" + fileName)) {
            assert is != null : "Resource not found: " + fileName;
            return new String(is.readAllBytes());
        }
    }
}
