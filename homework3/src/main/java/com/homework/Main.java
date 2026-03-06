package com.homework;

import com.homework.formatter.JsonFormatter;
import com.homework.formatter.MarkdownFormatter;
import com.homework.formatter.ReportFormatter;
import java.io.File;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    static class BadUsageException extends RuntimeException {
        BadUsageException(String msg) {
            super(msg);
        }
    }

    public static void main(String[] args) {
        try {
            run(args);
            System.exit(0);
        } catch (BadUsageException e) {
            System.err.println("ERROR: " + e.getMessage());
            System.exit(2);
        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void run(String[] args) throws Exception {
        String path = null;
        String format = null;
        String output = null;
        String from = null;
        String to = null;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--path", "-p" -> path = args[++i];
                case "--format", "-f" -> format = args[++i];
                case "--output", "-o" -> output = args[++i];
                case "--from" -> from = args[++i];
                case "--to" -> to = args[++i];
                default -> throw new BadUsageException("Unknown argument: " + args[i]);
            }
        }

        if (format == null) throw new BadUsageException("Format is required");
        if (!format.equals("json") && !format.equals("markdown")) throw new BadUsageException("Unsupported format: " + format);
        if (path == null) throw new BadUsageException("Path is required");
        if (output == null) throw new BadUsageException("Output is required");
        if (new File(output).exists()) throw new BadUsageException("Output file already exists: " + output);
        File outputParent = new File(output).getAbsoluteFile().getParentFile();
        if (outputParent != null && !outputParent.canWrite()) throw new BadUsageException("Output directory is not writable: " + outputParent);
        if (format.equals("json") && !output.endsWith(".json")) throw new BadUsageException("Wrong output extension");
        if (format.equals("markdown") && !output.endsWith(".md")) throw new BadUsageException("Wrong output extension");

        LocalDateTime fromDate = from != null ? parseDate(from) : null;
        LocalDateTime toDate = to != null ? parseDate(to) : null;
        if (fromDate != null && toDate != null && !fromDate.isBefore(toDate)) {
            throw new BadUsageException("from must be before to");
        }

        List<String> paths = resolvePaths(path);
        LogStats stats = LogAnalyzer.analyze(paths, fromDate, toDate);

        ReportFormatter formatter;
        if (format.equals("json")) {
            formatter = new JsonFormatter();
        } else {
            formatter = new MarkdownFormatter();
        }

        String result = formatter.format(stats, paths, fromDate, toDate);
        Files.writeString(Path.of(output), result);
        System.out.println("Report saved to " + output);
    }

    private static List<String> resolvePaths(String path) throws Exception {
        List<String> result = new ArrayList<>();
        if (path.contains("*") || path.contains("?")) {
            int lastSlash = path.lastIndexOf('/');
            String dir = lastSlash == -1 ? "." : path.substring(0, lastSlash);
            String pattern = lastSlash == -1 ? path : path.substring(lastSlash + 1);
            DirectoryStream<Path> stream = Files.newDirectoryStream(Path.of(dir), pattern);
            for (Path file : stream) {
                String name = file.toString();
                if (!name.endsWith(".log") && !name.endsWith(".txt"))
                    throw new BadUsageException("Unsupported file extension: " + file.getFileName());
                result.add(file.toAbsolutePath().toString());
            }
            stream.close();
            if (result.isEmpty()) throw new BadUsageException("No files found for pattern: " + path);
        } else {
            if (!new File(path).exists()) throw new BadUsageException("File not found: " + path);
            if (!path.endsWith(".log") && !path.endsWith(".txt")) throw new BadUsageException("Unsupported file extension");
            result.add(path);
        }
        return result;
    }

    private static LocalDateTime parseDate(String str) {
        try {
            return LocalDateTime.parse(str);
        } catch (Exception e1) {
            try {
                return LocalDate.parse(str).atStartOfDay();
            } catch (Exception e2) {
                throw new BadUsageException("Invalid date format: " + str);
            }
        }
    }
}
