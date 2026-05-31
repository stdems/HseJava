package config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonParser {
    public static Config load(Path path) throws IOException {
        Config config = Config.blank();
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(path.toFile());

        if (root.has("size")) {
            JsonNode size = root.get("size");
            if (size.has("width")) config.setWidth(size.get("width").asInt());
            if (size.has("height")) config.setHeight(size.get("height").asInt());
        }
        if (root.has("iteration_count")) config.setIterationCount(root.get("iteration_count").asInt());
        if (root.has("output_path")) config.setOutputPath(root.get("output_path").asText());
        if (root.has("threads")) config.setThreads(root.get("threads").asInt());
        if (root.has("seed")) config.setSeed(root.get("seed").asLong());
        if (root.has("symmetry_level")) config.setSymmetryLevel(root.get("symmetry_level").asInt());

        if (root.has("functions")) {
            List<String[]> functions = new ArrayList<>();
            for (JsonNode fn : root.get("functions")) {
                functions.add(new String[]{fn.get("name").asText(), fn.get("weight").asText()});
            }
            config.setFunctions(functions);
        }

        if (root.has("affine_params")) {
            List<double[]> affines = new ArrayList<>();
            for (JsonNode ap : root.get("affine_params")) {
                affines.add(new double[]{
                    ap.get("a").asDouble(), ap.get("b").asDouble(), ap.get("c").asDouble(),
                    ap.get("d").asDouble(), ap.get("e").asDouble(), ap.get("f").asDouble()
                });
            }
            config.setAffineParams(affines);
        }

        return config;
    }
}
