import config.CliParser;
import config.Config;
import config.JsonParser;
import config.Validator;
import flame.AffineTransform;
import flame.MultiRenderer;
import flame.Renderer;
import flame.SingleRenderer;
import flame.Variation;
import flame.Variations;
import model.FractalImage;
import output.ImageProcessor;
import output.ImageWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        try {
            Config cliConfig = CliParser.parse(args);

            Config config = new Config();
            if (cliConfig.getConfigPath() != null) {
                config.mergeFrom(JsonParser.load(Path.of(cliConfig.getConfigPath())));
            }
            config.mergeFrom(cliConfig);

            Validator.validate(config);

            List<AffineTransform> affines = buildAffines(config);
            List<Variation> variations = buildVariations(config);

            Renderer renderer = config.getThreads() == 1 ? new SingleRenderer(config.getSymmetryLevel()) : new MultiRenderer(config.getThreads(), config.getSymmetryLevel());

            FractalImage image = FractalImage.create(config.getWidth(), config.getHeight());
            renderer.render(image, affines, variations, config.getIterationCount(), 1000, config.getSeed());

            new ImageProcessor().process(image, 2.2);
            new ImageWriter().save(image, Path.of(config.getOutputPath()));
            log.info("Saved to {}", config.getOutputPath());

        } catch (Exception e) {
            log.error("Error: {}", e.getMessage(), e);
        }
    }

    private static List<AffineTransform> buildAffines(Config config) {
        List<AffineTransform> affines = new ArrayList<>();
        if (config.getAffineParams() != null && !config.getAffineParams().isEmpty()) {
            Random rnd = new Random(config.getSeed());
            for (double[] p : config.getAffineParams()) {
                affines.add(new AffineTransform(p[0], p[1], p[2], p[3], p[4], p[5], rnd.nextInt(256), rnd.nextInt(256), rnd.nextInt(256), 1.0));
            }
        } else {
            Random rnd = new Random(config.getSeed());
            for (int i = 0; i < 4; i++) {
                affines.add(AffineTransform.createRandom(rnd));
            }
        }
        return affines;
    }

    private static List<Variation> buildVariations(Config config) {
        List<Variation> variations = new ArrayList<>();
        if (config.getFunctions() != null && !config.getFunctions().isEmpty()) {
            for (String[] fn : config.getFunctions()) {
                variations.add(makeVariation(fn[0], Double.parseDouble(fn[1])));
            }
        } else {
            variations.add(new Variations.Swirl());
        }
        return variations;
    }

    private static Variation makeVariation(String name, double weight) {
        return switch (name) {
            case "sinusoidal" -> new Variations.Sinusoidal(weight);
            case "spherical"  -> new Variations.Spherical(weight);
            case "swirl"      -> new Variations.Swirl(weight);
            case "horseshoe"  -> new Variations.Horseshoe(weight);
            case "heart"      -> new Variations.Heart(weight);
            default -> throw new IllegalArgumentException("Unknown variation: " + name);
        };
    }
}
