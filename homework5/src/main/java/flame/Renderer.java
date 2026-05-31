package flame;

import model.FractalImage;
import java.util.List;

public interface Renderer {
    FractalImage render(FractalImage canvas, List<AffineTransform> affines, List<Variation> variations,
                        int samples, int iterPerSample, long seed);
}
