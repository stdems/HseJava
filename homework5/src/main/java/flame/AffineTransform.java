package flame;

import model.Point;
import java.util.Random;

public class AffineTransform {
    public double a, b, c, d, e, f;
    public int r, g, b_color;
    public double weight;

    public AffineTransform(double a, double b, double c, double d, double e, double f,
                           int r, int g, int b_color, double weight) {
        this.a = a;
        this.b = b;
        this.c = c;
        this.d = d;
        this.e = e;
        this.f = f;
        this.r = r;
        this.g = g;
        this.b_color = b_color;
        this.weight = weight;
    }

    public Point apply(Point p) {
        return new Point(a * p.x() + b * p.y() + c, d * p.x() + e * p.y() + f);
    }

    public static AffineTransform createRandom(Random rnd) {
        double a, b, c, d, e, f;
        do {
            a = rnd.nextDouble() * 2 - 1;
            b = rnd.nextDouble() * 2 - 1;
            d = rnd.nextDouble() * 2 - 1;
            e = rnd.nextDouble() * 2 - 1;
        } while (!(a * a + d * d < 1
                && b * b + e * e < 1
                && a * a + b * b + d * d + e * e < 1 + (a * e - b * d) * (a * e - b * d)));
        c = rnd.nextDouble() * 2 - 1;
        f = rnd.nextDouble() * 2 - 1;
        int r = rnd.nextInt(256);
        int g = rnd.nextInt(256);
        int bColor = rnd.nextInt(256);
        return new AffineTransform(a, b, c, d, e, f, r, g, bColor, 1.0);
    }
}
