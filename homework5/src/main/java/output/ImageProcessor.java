package output;

import model.FractalImage;
import model.Pixel;

public class ImageProcessor {
    public void process(FractalImage image, double gamma) {
        double maxLog = 0;
        for (Pixel pixel : image.data) {
            if (pixel.hits > 0) {
                double val = Math.log10(pixel.hits);
                if (val > maxLog) {
                    maxLog = val;
                }
            }
        }

        for (Pixel pixel : image.data) {
            if (pixel.hits > 0) {
                double normal = Math.log10(pixel.hits) / maxLog;
                pixel.r = (int) (pixel.r * Math.pow(normal, 1.0 / gamma));
                pixel.g = (int) (pixel.g * Math.pow(normal, 1.0 / gamma));
                pixel.b = (int) (pixel.b * Math.pow(normal, 1.0 / gamma));
            }
        }
    }
}
