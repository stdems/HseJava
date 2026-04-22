package config;

import java.util.ArrayList;
import java.util.List;

public class CliParser {
    public static Config parse(String[] args) {
        Config config = Config.blank();
        int i = 0;
        while (i < args.length) {
            String arg = args[i];
            switch (arg) {
                case "-w", "--width" -> config.setWidth(Integer.parseInt(args[++i]));
                case "-h", "--height" -> config.setHeight(Integer.parseInt(args[++i]));
                case "--seed" -> config.setSeed((long) Double.parseDouble(args[++i]));
                case "-i", "--iteration-count" -> config.setIterationCount(Integer.parseInt(args[++i]));
                case "-o", "--output-path" -> config.setOutputPath(args[++i]);
                case "-t", "--threads" -> config.setThreads(Integer.parseInt(args[++i]));
                case "-s", "--symmetry-level" -> config.setSymmetryLevel(Integer.parseInt(args[++i]));
                case "-ap", "--affine-params" -> config.setAffineParams(parseAffineParams(args[++i]));
                case "-f", "--functions" -> config.setFunctions(parseFunctions(args[++i]));
                case "--config" -> config.setConfigPath(args[++i]);
            }
            i++;
        }
        return config;
    }

    private static List<double[]> parseAffineParams(String s) {
        List<double[]> result = new ArrayList<>();
        for (String part : s.split("/")) {
            String[] tokens = part.split(",");
            double[] arr = new double[6];
            for (int i = 0; i < 6; i++) {
                arr[i] = Double.parseDouble(tokens[i]);
            }
            result.add(arr);
        }
        return result;
    }

    private static List<String[]> parseFunctions(String s) {
        List<String[]> result = new ArrayList<>();
        for (String part : s.split(",")) {
            result.add(part.split(":"));
        }
        return result;
    }
}
