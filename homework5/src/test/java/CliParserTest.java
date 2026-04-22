import config.CliParser;
import config.Config;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CliParserTest {

    @Test
    void shortWidthFlag() {
        Config c = CliParser.parse(new String[]{"-w", "800"});
        assertEquals(800, c.getWidth());
    }

    @Test
    void longWidthFlag() {
        Config c = CliParser.parse(new String[]{"--width", "1024"});
        assertEquals(1024, c.getWidth());
    }

    @Test
    void heightFlag() {
        Config c = CliParser.parse(new String[]{"-h", "600"});
        assertEquals(600, c.getHeight());
    }

    @Test
    void longHeightFlag() {
        Config c = CliParser.parse(new String[]{"--height", "768"});
        assertEquals(768, c.getHeight());
    }

    @Test
    void seedFlag() {
        Config c = CliParser.parse(new String[]{"--seed", "42"});
        assertEquals(42L, c.getSeed());
    }

    @Test
    void seedFlagFloat() {
        Config c = CliParser.parse(new String[]{"--seed", "32.123531"});
        assertEquals(32L, c.getSeed());
    }

    @Test
    void iterationCountFlag() {
        Config c = CliParser.parse(new String[]{"-i", "5000"});
        assertEquals(5000, c.getIterationCount());
    }

    @Test
    void longIterationCountFlag() {
        Config c = CliParser.parse(new String[]{"--iteration-count", "3000"});
        assertEquals(3000, c.getIterationCount());
    }

    @Test
    void outputPathFlag() {
        Config c = CliParser.parse(new String[]{"-o", "out.png"});
        assertEquals("out.png", c.getOutputPath());
    }

    @Test
    void threadsFlag() {
        Config c = CliParser.parse(new String[]{"-t", "4"});
        assertEquals(4, c.getThreads());
    }

    @Test
    void symmetryLevelFlag() {
        Config c = CliParser.parse(new String[]{"-s", "6"});
        assertEquals(6, c.getSymmetryLevel());
    }

    @Test
    void functionsFlag() {
        Config c = CliParser.parse(new String[]{"-f", "swirl:1.0,horseshoe:0.8"});
        assertNotNull(c.getFunctions());
        assertEquals(2, c.getFunctions().size());
        assertEquals("swirl", c.getFunctions().get(0)[0]);
        assertEquals("1.0", c.getFunctions().get(0)[1]);
        assertEquals("horseshoe", c.getFunctions().get(1)[0]);
        assertEquals("0.8", c.getFunctions().get(1)[1]);
    }

    @Test
    void affineParamsFlag() {
        Config c = CliParser.parse(new String[]{"-ap", "0.5,0.1,0.2,0.3,0.4,0.5"});
        assertNotNull(c.getAffineParams());
        assertEquals(1, c.getAffineParams().size());
        assertEquals(0.5, c.getAffineParams().get(0)[0], 1e-6);
        assertEquals(0.1, c.getAffineParams().get(0)[1], 1e-6);
        assertEquals(0.5, c.getAffineParams().get(0)[5], 1e-6);
    }

    @Test
    void affineParamsMultiple() {
        Config c = CliParser.parse(new String[]{"--affine-params", "1.0,0.0,0.0,0.0,1.0,0.0/0.5,0.5,0.0,0.0,0.5,0.0"});
        assertEquals(2, c.getAffineParams().size());
    }

    @Test
    void configPathFlag() {
        Config c = CliParser.parse(new String[]{"--config", "/tmp/cfg.json"});
        assertEquals("/tmp/cfg.json", c.getConfigPath());
    }

    @Test
    void missingFlagsLeaveNull() {
        Config c = CliParser.parse(new String[]{});
        assertNull(c.getWidth());
        assertNull(c.getHeight());
        assertNull(c.getSeed());
        assertNull(c.getIterationCount());
        assertNull(c.getOutputPath());
        assertNull(c.getThreads());
        assertNull(c.getSymmetryLevel());
        assertNull(c.getAffineParams());
        assertNull(c.getFunctions());
    }

    @Test
    void multipleFlags() {
        Config c = CliParser.parse(new String[]{"-w", "1920", "-h", "1080", "-t", "2"});
        assertEquals(1920, c.getWidth());
        assertEquals(1080, c.getHeight());
        assertEquals(2, c.getThreads());
    }
}
