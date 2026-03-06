package com.homework;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public class LogAnalyzer {
    public static LogStats analyze(List<String> paths, LocalDateTime from, LocalDateTime to) throws IOException {
        LogStats stats = new LogStats();
        for (String path : paths) {
            try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    LogEntry entry = LogParser.parse(line);
                    if (entry == null) continue;
                    if (from != null && entry.time().isBefore(from)) continue;
                    if (to != null && entry.time().isAfter(to)) continue;
                    stats.add(entry);
                }
            }
        }
        return stats;
    }
}
