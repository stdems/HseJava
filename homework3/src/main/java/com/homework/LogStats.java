package com.homework;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class LogStats {
    private int totalRequests = 0;
    private long maxSize = 0;
    private long totalSize = 0;
    private final ArrayList<Long> allSizes = new ArrayList<>();
    private final HashMap<String, Integer> resourceCounts = new HashMap<>();
    private final HashMap<Integer, Integer> codeCounts = new HashMap<>();
    private final HashMap<LocalDate, Integer> dateCounts = new HashMap<>();

    public void add(LogEntry e) {
        totalRequests++;
        totalSize += e.bodySize();
        if (e.bodySize() > maxSize) {
            maxSize = e.bodySize();
        }
        allSizes.add(e.bodySize());
        resourceCounts.put(e.resource(), resourceCounts.getOrDefault(e.resource(), 0) + 1);
        codeCounts.put(e.status(), codeCounts.getOrDefault(e.status(), 0) + 1);
        LocalDate date = e.time().toLocalDate();
        dateCounts.put(date, dateCounts.getOrDefault(date, 0) + 1);
    }

    public int getTotalRequests() {
        return totalRequests;
    }

    public double getAverageSize() {
        if (totalRequests == 0) {
            return 0;
        }
        return totalSize / (double) totalRequests;
    }

    public long getMaxSize() {
        return maxSize;
    }

    public double getPercentilSize() {
        if (allSizes.isEmpty()) {
            return 0;
        }
        ArrayList<Long> sorted = new ArrayList<>(allSizes);
        Collections.sort(sorted);
        int idx = (int)Math.ceil(0.95 * allSizes.size()) - 1;
        if (idx < 0) {
            idx = 0;
        }
        return sorted.get(idx);
    }

    public HashMap<String, Integer> getResourceCounts() {
        return resourceCounts;
    }

    public HashMap<Integer, Integer> getCodeCounts() {
        return codeCounts;
    }

    public HashMap<LocalDate, Integer> getDateCounts() {
        return dateCounts;
    }
}
