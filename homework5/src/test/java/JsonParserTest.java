import config.Config;
import config.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class JsonParserTest {
    @TempDir
    Path tempDir;

    @Test
    void parsesBasicFields() throws IOException {
        String json = """
                {
                  "size": {"width": 1280, "height": 720},
                  "iteration_count": 1000,
                  "output_path": "out.png",
                  "threads": 4,
                  "seed": 42,
                  "symmetry_level": 3,
                  "functions": [
                    {"name": "swirl", "weight": 1.0},
                    {"name": "heart", "weight": 0.5}
                  ],
                  "affine_params": []
                }
                """;
        Path file = tempDir.resolve("config.json");
        Files.writeString(file, json);

        Config c = JsonParser.load(file);

        assertEquals(1280, c.getWidth());
        assertEquals(720, c.getHeight());
        assertEquals(1000, c.getIterationCount());
        assertEquals("out.png", c.getOutputPath());
        assertEquals(4, c.getThreads());
        assertEquals(42L, c.getSeed());
        assertEquals(3, c.getSymmetryLevel());
        assertNotNull(c.getFunctions());
        assertEquals(2, c.getFunctions().size());
        assertEquals("swirl", c.getFunctions().get(0)[0]);
        assertEquals("1.0", c.getFunctions().get(0)[1]);
        assertEquals("heart", c.getFunctions().get(1)[0]);
    }

    @Test
    void parsesAffineParams() throws IOException {
        String json = """
                {
                  "size": {"width": 100, "height": 100},
                  "affine_params": [
                    {"a": 0.5, "b": 0.1, "c": 0.2, "d": 0.0, "e": 0.7, "f": 0.3}
                  ]
                }
                """;
        Path file = tempDir.resolve("config2.json");
        Files.writeString(file, json);

        Config c = JsonParser.load(file);

        assertNotNull(c.getAffineParams());
        assertEquals(1, c.getAffineParams().size());
        assertEquals(0.5, c.getAffineParams().get(0)[0], 1e-6);
        assertEquals(0.1, c.getAffineParams().get(0)[1], 1e-6);
        assertEquals(0.7, c.getAffineParams().get(0)[4], 1e-6);
    }

    @Test
    void parsesFloatSeed() throws IOException {
        String json = """
                {
                  "size": {"width": 100, "height": 100},
                  "seed": 2.13
                }
                """;
        Path file = tempDir.resolve("config3.json");
        Files.writeString(file, json);

        Config c = JsonParser.load(file);

        assertEquals(2L, c.getSeed());
    }
}
