package flame;

import model.Point;

public interface Variation {
    Point apply(Point p);

    double weight();
}
