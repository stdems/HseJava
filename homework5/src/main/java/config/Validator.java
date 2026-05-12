package config;

import java.util.List;
import java.util.Set;

public class Validator {
    private static final Set<String> VALID_FUNCTIONS = Set.of(
            "sinusoidal", "spherical", "swirl", "horseshoe", "heart"
    );

    public static void validate(Config c) {
        if (c.getWidth() <= 0) throw new IllegalArgumentException("width must be > 0, got: " + c.getWidth());
        if (c.getHeight() <= 0) throw new IllegalArgumentException("height must be > 0, got: " + c.getHeight());
        if (c.getThreads() <= 0) throw new IllegalArgumentException("threads must be > 0, got: " + c.getThreads());
        if (c.getIterationCount() <= 0) throw new IllegalArgumentException("iterationCount must be > 0, got: " + c.getIterationCount());
        if (c.getSymmetryLevel() < 1) throw new IllegalArgumentException("symmetryLevel must be >= 1, got: " + c.getSymmetryLevel());

        List<String[]> functions = c.getFunctions();
        if (functions != null) {
            for (String[] fn : functions) {
                if (!VALID_FUNCTIONS.contains(fn[0])) {
                    throw new IllegalArgumentException("Unknown function: " + fn[0]);
                }
                if (Double.parseDouble(fn[1]) <= 0) {
                    throw new IllegalArgumentException("Function weight must be > 0 for: " + fn[0]);
                }
            }
        }

        List<double[]> affineParams = c.getAffineParams();
        if (affineParams != null) {
            for (double[] ap : affineParams) {
                if (ap.length != 6) {
                    throw new IllegalArgumentException("Each affine params array must have exactly 6 elements");
                }
            }
        }
    }
}
