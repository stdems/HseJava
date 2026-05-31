package flame;

import model.FractalImage;
import model.Pixel;
import model.Point;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;

public class SingleRenderer implements Renderer {
    private static final Logger log = LoggerFactory.getLogger(SingleRenderer.class);

    private final int symmetryLevel;

    public SingleRenderer(int symmetryLevel) {
        this.symmetryLevel = symmetryLevel;
    }

    public SingleRenderer() {
        this(1);
    }

    public FractalImage render(FractalImage canvas, List<AffineTransform> affines, List<Variation> variations,
                               int samples, int iterPerSample, long seed) {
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
            if (samples >= 10 && s % (samples / 10) == 0) {
                log.info("Progress: {}%", s * 100 / samples);
            }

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

                int px = (int) ((point.x() + 1.5) / 3.0 * canvas.width);
                int py = (int) ((point.y() + 1.5) / 3.0 * canvas.height);

                double cx = canvas.width / 2.0;
                double cy = canvas.height / 2.0;
                double dx = px - cx;
                double dy = py - cy;

                for (int k = 0; k < symmetryLevel; k++) {
                    double angle = 2 * Math.PI * k / symmetryLevel;
                    int rx = (int) (cx + dx * Math.cos(angle) - dy * Math.sin(angle));
                    int ry = (int) (cy + dx * Math.sin(angle) + dy * Math.cos(angle));
                    if (canvas.contains(rx, ry)) {
                        Pixel pixel = canvas.pixel(rx, ry);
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

        return canvas;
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
