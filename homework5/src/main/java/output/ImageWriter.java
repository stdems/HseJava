package output;

import model.FractalImage;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;

public class ImageWriter {
    public void save(FractalImage image, Path path) throws IOException {
        BufferedImage buf = new BufferedImage(image.width, image.height, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < image.height; y++) {
            for (int x = 0; x < image.width; x++) {
                model.Pixel p = image.pixel(x, y);
                buf.setRGB(x, y, new Color(
                        Math.min(255, Math.max(0, p.r)),
                        Math.min(255, Math.max(0, p.g)),
                        Math.min(255, Math.max(0, p.b))
                ).getRGB());
            }
        }
        ImageIO.write(buf, "png", path.toFile());
    }
}
