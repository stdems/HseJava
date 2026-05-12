package flame;

import model.Point;

public class Variations {

    public static class Sinusoidal implements Variation {
        private final double weight;

        public Sinusoidal(double weight) { this.weight = weight; }
        public Sinusoidal() { this(1.0); }

        public double weight() { return weight; }

        public Point apply(Point p) {
            return new Point(Math.sin(p.x()), Math.sin(p.y()));
        }
    }

    public static class Spherical implements Variation {
        private final double weight;

        public Spherical(double weight) { this.weight = weight; }
        public Spherical() { this(1.0); }

        public double weight() { return weight; }

        public Point apply(Point p) {
            double r2 = p.x() * p.x() + p.y() * p.y();
            return new Point(p.x() / r2, p.y() / r2);
        }
    }

    public static class Swirl implements Variation {
        private final double weight;

        public Swirl(double weight) { this.weight = weight; }
        public Swirl() { this(1.0); }

        public double weight() { return weight; }

        public Point apply(Point p) {
            double r2 = p.x() * p.x() + p.y() * p.y();
            double x = p.x() * Math.sin(r2) - p.y() * Math.cos(r2);
            double y = p.x() * Math.cos(r2) + p.y() * Math.sin(r2);
            return new Point(x, y);
        }
    }

    public static class Horseshoe implements Variation {
        private final double weight;

        public Horseshoe(double weight) { this.weight = weight; }
        public Horseshoe() { this(1.0); }

        public double weight() { return weight; }

        public Point apply(Point p) {
            double r = Math.sqrt(p.x() * p.x() + p.y() * p.y());
            double x = (p.x() - p.y()) * (p.x() + p.y()) / r;
            double y = 2 * p.x() * p.y() / r;
            return new Point(x, y);
        }
    }

    public static class Heart implements Variation {
        private final double weight;

        public Heart(double weight) { this.weight = weight; }
        public Heart() { this(1.0); }

        public double weight() { return weight; }

        public Point apply(Point p) {
            double r = Math.sqrt(p.x() * p.x() + p.y() * p.y());
            double theta = Math.atan2(p.y(), p.x());
            double x = r * Math.sin(theta * r);
            double y = -r * Math.cos(theta * r);
            return new Point(x, y);
        }
    }
}
