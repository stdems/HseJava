package cache;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;

public class FileStorage {
    private final String cacheDir;

    public FileStorage(String cacheDir) {
        this.cacheDir = cacheDir;
    }

    public void write(String fileName, String content) throws IOException {
        new File(cacheDir).mkdirs();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(cacheDir + fileName))) {
            writer.write(content);
        }
    }

    public String read(String fileName) throws IOException {
        File file = new File(cacheDir + fileName);
        if (!file.exists()) {
            throw new IOException("Cache file not found: " + fileName);
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }

    public boolean exists(String fileName) {
        return new File(cacheDir + fileName).exists();
    }

    public void delete(String fileName) {
        new File(cacheDir + fileName).delete();
    }

    public void deleteAll() {
        File dir = new File(cacheDir);
        if (!dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            Arrays.stream(files).forEach(File::delete);
        }
    }
}
