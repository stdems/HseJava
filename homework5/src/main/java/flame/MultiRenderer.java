package flame;

import model.FractalImage;
import model.Pixel;
import model.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class MultiRenderer implements Renderer {
    private static final Logger log = LoggerFactory.getLogger(MultiRenderer.class);

    private final int threads;
    private final int symmetryLevel;

    public MultiRenderer(int threads, int symmetryLevel) {
        this.threads = threads;
        this.symmetryLevel = symmetryLevel;
    }

    public MultiRenderer(int threads) {
        this(threads, 1);
    }

    public FractalImage render(FractalImage canvas, List<AffineTransform> affines, List<Variation> variations,
                               int samples, int iterPerSample, long seed) {
        log.info("Starting render with {} threads", threads);

        int base = samples / threads;
        int remainder = samples % threads;

        List<Callable<FractalImage>> tasks = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            int threadSamples = base + (t < remainder ? 1 : 0);
            long threadSeed = seed + t;
            tasks.add(() -> renderBuffer(canvas.width, canvas.height, affines, variations, threadSamples, iterPerSample, threadSeed));
        }

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        List<FractalImage> buffers = new ArrayList<>();
        try {
            List<Future<FractalImage>> futures = executor.invokeAll(tasks);
            for (Future<FractalImage> f : futures) {
                buffers.add(f.get());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            executor.shutdown();
        }

        for (int y = 0; y < canvas.height; y++) {
            for (int x = 0; x < canvas.width; x++) {
                long totalHits = 0;
                double sumR = 0, sumG = 0, sumB = 0;
                for (FractalImage buf : buffers) {
                    Pixel p = buf.pixel(x, y);
                    totalHits += p.hits;
                    sumR += (double) p.r * p.hits;
                    sumG += (double) p.g * p.hits;
                    sumB += (double) p.b * p.hits;
                }
                Pixel out = canvas.pixel(x, y);
                out.hits = (int) Math.min(totalHits, Integer.MAX_VALUE);
                if (totalHits > 0) {
                    out.r = (int) (sumR / totalHits);
                    out.g = (int) (sumG / totalHits);
                    out.b = (int) (sumB / totalHits);
                }
            }
        }

        return canvas;
    }

    private FractalImage renderBuffer(int width, int height, List<AffineTransform> affines, List<Variation> variations,
                                      int samples, int iterPerSample, long seed) {
        FractalImage buffer = FractalImage.create(width, height);
        Random rnd = new Random(seed);

        double totalAffineWeight = 0;
        for (AffineTransform a : affines) {
            totalAffineWeight += a.weight;
        }
        double totalVariationWeight = 0;
        for (Variation v : variations) {
            totalVariationWeight += v.weight();
        }

        for (int s = 0; s < samples; s++) {
            double x = rnd.nextDouble() * 3.0 - 1.5;
            double y = rnd.nextDouble() * 3.0 - 1.5;
            Point point = new Point(x, y);

            int cr = 0, cg = 0, cb = 0;

            for (int i = 0; i < iterPerSample; i++) {
                AffineTransform affine = selectWeightedAffine(affines, totalAffineWeight, rnd);
                point = affine.apply(point);

                Variation variation = selectWeightedVariation(variations, totalVariationWeight, rnd);
                point = variation.apply(point);

                cr = (cr + affine.r) / 2;
                cg = (cg + affine.g) / 2;
                cb = (cb + affine.b_color) / 2;

                if (i < 20) {
                    continue;
                }

                int px = (int) ((point.x() + 1.5) / 3.0 * width);
                int py = (int) ((point.y() + 1.5) / 3.0 * height);

                double cx = width / 2.0;
                double cy = height / 2.0;
                double dx = px - cx;
                double dy = py - cy;

                for (int k = 0; k < symmetryLevel; k++) {
                    double angle = 2 * Math.PI * k / symmetryLevel;
                    int rx = (int) (cx + dx * Math.cos(angle) - dy * Math.sin(angle));
                    int ry = (int) (cy + dx * Math.sin(angle) + dy * Math.cos(angle));
                    if (buffer.contains(rx, ry)) {
                        Pixel pixel = buffer.pixel(rx, ry);
                        if (pixel.hits == 0) {
                            pixel.r = cr;
                            pixel.g = cg;
                            pixel.b = cb;
                        } else {
                            pixel.r = (pixel.r + cr) / 2;
                            pixel.g = (pixel.g + cg) / 2;
                            pixel.b = (pixel.b + cb) / 2;
                        }
                        pixel.hits++;
                    }
                }
            }
        }

        return buffer;
    }

    private AffineTransform selectWeightedAffine(List<AffineTransform> affines, double totalWeight, Random rnd) {
        double pick = rnd.nextDouble() * totalWeight;
        double cumulative = 0;
        for (AffineTransform a : affines) {
            cumulative += a.weight;
            if (pick < cumulative) {
                return a;
            }
        }
        return affines.get(affines.size() - 1);
    }

    private Variation selectWeightedVariation(List<Variation> variations, double totalWeight, Random rnd) {
        double pick = rnd.nextDouble() * totalWeight;
        double cumulative = 0;
        for (Variation v : variations) {
            cumulative += v.weight();
            if (pick < cumulative) {
                return v;
            }
        }
        return variations.get(variations.size() - 1);
    }
}
