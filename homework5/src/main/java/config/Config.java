package config;

import java.util.List;

public class Config {
    private Integer width;
    private Integer height;
    private Long seed;
    private Integer iterationCount;
    private String outputPath;
    private Integer threads;
    private Integer symmetryLevel;
    private List<double[]> affineParams;
    private List<String[]> functions;
    private String configPath;

    public Config() {
        width = 1920;
        height = 1080;
        seed = 5L;
        iterationCount = 2500;
        outputPath = "result.png";
        threads = 1;
        symmetryLevel = 1;
    }

    public static Config blank() {
        Config c = new Config();
        c.width = null;
        c.height = null;
        c.seed = null;
        c.iterationCount = null;
        c.outputPath = null;
        c.threads = null;
        c.symmetryLevel = null;
        return c;
    }

    public Integer getWidth() { return width; }
    public void setWidth(Integer width) { this.width = width; }

    public Integer getHeight() { return height; }
    public void setHeight(Integer height) { this.height = height; }

    public Long getSeed() { return seed; }
    public void setSeed(Long seed) { this.seed = seed; }

    public Integer getIterationCount() { return iterationCount; }
    public void setIterationCount(Integer iterationCount) { this.iterationCount = iterationCount; }

    public String getOutputPath() { return outputPath; }
    public void setOutputPath(String outputPath) { this.outputPath = outputPath; }

    public Integer getThreads() { return threads; }
    public void setThreads(Integer threads) { this.threads = threads; }

    public Integer getSymmetryLevel() { return symmetryLevel; }
    public void setSymmetryLevel(Integer symmetryLevel) { this.symmetryLevel = symmetryLevel; }

    public List<double[]> getAffineParams() { return affineParams; }
    public void setAffineParams(List<double[]> affineParams) { this.affineParams = affineParams; }

    public List<String[]> getFunctions() { return functions; }
    public void setFunctions(List<String[]> functions) { this.functions = functions; }

    public String getConfigPath() { return configPath; }
    public void setConfigPath(String configPath) { this.configPath = configPath; }

    public void mergeFrom(Config overlay) {
        if (overlay.width != null)          width          = overlay.width;
        if (overlay.height != null)         height         = overlay.height;
        if (overlay.seed != null)           seed           = overlay.seed;
        if (overlay.iterationCount != null) iterationCount = overlay.iterationCount;
        if (overlay.outputPath != null)     outputPath     = overlay.outputPath;
        if (overlay.threads != null)        threads        = overlay.threads;
        if (overlay.symmetryLevel != null)  symmetryLevel  = overlay.symmetryLevel;
        if (overlay.affineParams != null)   affineParams   = overlay.affineParams;
        if (overlay.functions != null)      functions      = overlay.functions;
    }
}
