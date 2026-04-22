import flame.AffineTransform;
import flame.MultiRenderer;
import flame.SingleRenderer;
import flame.Variation;
import flame.Variations;
import model.FractalImage;
import output.ImageProcessor;
import output.ImageWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

public class BenchmarkTest {
    private static final int WIDTH = 400;
    private static final int HEIGHT = 300;
    private static final long SEED = 42;

    private List<AffineTransform> affines() {
        Random rnd = new Random(SEED);
        return List.of(
                AffineTransform.createRandom(rnd),
                AffineTransform.createRandom(rnd),
                AffineTransform.createRandom(rnd),
                AffineTransform.createRandom(rnd)
        );
    }

    private List<Variation> variations() {
        return List.of(new Variations.Swirl(), new Variations.Horseshoe());
    }

    @Test
    void singleRendererProducesValidImage() {
        FractalImage image = FractalImage.create(WIDTH, HEIGHT);
        new SingleRenderer().render(image, affines(), variations(), 20, 500, SEED);
        assertNotNull(image);
        assertEquals(WIDTH, image.width);
        assertEquals(HEIGHT, image.height);
    }

    @Test
    void multiRendererProducesValidImage() {
        FractalImage image = FractalImage.create(WIDTH, HEIGHT);
        new MultiRenderer(4).render(image, affines(), variations(), 20, 500, SEED);
        assertNotNull(image);
        assertEquals(WIDTH, image.width);
        assertEquals(HEIGHT, image.height);
    }

    @Test
    void imageProcessorRunsOnRenderedImage() {
        FractalImage image = FractalImage.create(WIDTH, HEIGHT);
        new SingleRenderer().render(image, affines(), variations(), 20, 500, SEED);
        assertDoesNotThrow(() -> new ImageProcessor().process(image, 2.2));
    }

    @Test
    void imageWriterSavesToFile(@TempDir Path tmpDir) throws Exception {
        FractalImage image = FractalImage.create(100, 100);
        new SingleRenderer().render(image, affines(), variations(), 5, 100, SEED);
        new ImageProcessor().process(image, 2.2);
        Path out = tmpDir.resolve("test.png");
        new ImageWriter().save(image, out);
        assertTrue(out.toFile().exists());
        assertTrue(out.toFile().length() > 0);
    }

    @Test
    void singleRendererWithSymmetry() {
        FractalImage image = FractalImage.create(WIDTH, HEIGHT);
        new SingleRenderer(4).render(image, affines(), variations(), 10, 200, SEED);
        assertNotNull(image);
    }

    @Test
    void multiRendererWithSymmetry() {
        FractalImage image = FractalImage.create(WIDTH, HEIGHT);
        new MultiRenderer(2, 3).render(image, affines(), variations(), 10, 200, SEED);
        assertNotNull(image);
    }

    @Test
    void fractalImageContains() {
        FractalImage image = FractalImage.create(100, 80);
        assertTrue(image.contains(0, 0));
        assertTrue(image.contains(99, 79));
        assertFalse(image.contains(-1, 0));
        assertFalse(image.contains(100, 0));
        assertFalse(image.contains(0, 80));
    }

    @Test
    void multiRendererFasterThanSingle() {
        List<AffineTransform> a = affines();
        List<Variation> v = variations();
        int samples = 20000;
        int iters = 500;
        int bigW = 800, bigH = 600;

        new SingleRenderer().render(FractalImage.create(bigW, bigH), a, v, 200, 200, SEED);
        new MultiRenderer(4).render(FractalImage.create(bigW, bigH), a, v, 200, 200, SEED);

        FractalImage img1 = FractalImage.create(bigW, bigH);
        long t1 = System.nanoTime();
        new SingleRenderer().render(img1, a, v, samples, iters, SEED);
        long singleNs = System.nanoTime() - t1;

        FractalImage img2 = FractalImage.create(bigW, bigH);
        long t2 = System.nanoTime();
        new MultiRenderer(4).render(img2, a, v, samples, iters, SEED);
        long multiNs = System.nanoTime() - t2;

        System.out.printf("SingleRenderer: %.1f ms%n", singleNs / 1e6);
        System.out.printf("MultiRenderer(4): %.1f ms%n", multiNs / 1e6);

        boolean underJacoco = ManagementFactory.getRuntimeMXBean().getInputArguments()
                .stream().anyMatch(arg -> arg.contains("jacoco"));
        assumeFalse(underJacoco, "Skipping timing assertion: JaCoCo instrumentation skews multi-thread perf");
        assertTrue(multiNs < singleNs, "MultiRenderer should be faster than SingleRenderer");
    }
}
