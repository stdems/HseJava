package parser;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import model.Launch;
import java.util.Arrays;
import java.util.List;

public class LaunchParser {
    private final Gson gson = new Gson();

    public LaunchParser() {}

    public List<Launch> parseList(String json) {
        try {
            return Arrays.asList(gson.fromJson(json, Launch[].class));
        } catch (JsonSyntaxException e) {
            throw new RuntimeException("Failed to parse JSON array: " + e.getMessage());
        }
    }

    public Launch parseSingle(String json) {
        try {
            return gson.fromJson(json, Launch.class);
        } catch (JsonSyntaxException e) {
            throw new RuntimeException("Failed to parse JSON object: " + e.getMessage());
        }
    }
}
