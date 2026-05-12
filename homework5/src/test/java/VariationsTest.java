import flame.AffineTransform;
import flame.Variations;
import model.Point;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class VariationsTest {
    private static final double DELTA = 1e-6;

    @Test
    void sinusoidal() {
        Point r = new Variations.Sinusoidal().apply(new Point(1.0, 0.5));
        assertEquals(Math.sin(1.0), r.x(), DELTA);
        assertEquals(Math.sin(0.5), r.y(), DELTA);
    }

    @Test
    void sphericalUnit() {
        Point r = new Variations.Spherical().apply(new Point(1.0, 0.0));
        assertEquals(1.0, r.x(), DELTA);
        assertEquals(0.0, r.y(), DELTA);
    }

    @Test
    void sphericalScaled() {
        Point r = new Variations.Spherical().apply(new Point(2.0, 0.0));
        assertEquals(0.5, r.x(), DELTA);
        assertEquals(0.0, r.y(), DELTA);
    }

    @Test
    void swirl() {
        Point r = new Variations.Swirl().apply(new Point(1.0, 0.0));
        assertEquals(Math.sin(1.0), r.x(), DELTA);
        assertEquals(Math.cos(1.0), r.y(), DELTA);
    }

    @Test
    void horseshoe() {
        Point r = new Variations.Horseshoe().apply(new Point(1.0, 0.0));
        assertEquals(1.0, r.x(), DELTA);
        assertEquals(0.0, r.y(), DELTA);
    }

    @Test
    void heart() {
        Point r = new Variations.Heart().apply(new Point(1.0, 0.0));
        assertEquals(0.0, r.x(), DELTA);
        assertEquals(-1.0, r.y(), DELTA);
    }

    @Test
    void affineTransformApply() {
        AffineTransform t = new AffineTransform(2.0, 0.0, 1.0, 0.0, 3.0, 2.0, 0, 0, 0, 1.0);
        Point r = t.apply(new Point(1.0, 1.0));
        assertEquals(3.0, r.x(), DELTA);
        assertEquals(5.0, r.y(), DELTA);
    }

    @Test
    void affineTransformIdentity() {
        AffineTransform t = new AffineTransform(1.0, 0.0, 0.0, 0.0, 1.0, 0.0, 0, 0, 0, 1.0);
        Point r = t.apply(new Point(3.0, -2.0));
        assertEquals(3.0, r.x(), DELTA);
        assertEquals(-2.0, r.y(), DELTA);
    }

    @Test
    void variationWeightDefault() {
        assertEquals(1.0, new Variations.Sinusoidal().weight(), DELTA);
        assertEquals(1.0, new Variations.Spherical().weight(), DELTA);
        assertEquals(1.0, new Variations.Swirl().weight(), DELTA);
        assertEquals(1.0, new Variations.Horseshoe().weight(), DELTA);
        assertEquals(1.0, new Variations.Heart().weight(), DELTA);
    }

    @Test
    void variationWeightCustom() {
        assertEquals(0.8, new Variations.Swirl(0.8).weight(), DELTA);
        assertEquals(2.5, new Variations.Horseshoe(2.5).weight(), DELTA);
    }
}
