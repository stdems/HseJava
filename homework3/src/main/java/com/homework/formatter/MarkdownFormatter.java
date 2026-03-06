package com.homework.formatter;

import com.homework.LogStats;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MarkdownFormatter implements ReportFormatter {
    @Override
    public String format(LogStats stats, List<String> files, LocalDateTime from, LocalDateTime to) {
        StringBuilder sb = new StringBuilder();
        sb.append("General Information\n\n");
        sb.append("| Metric | Value |\n");
        sb.append("|---|---|\n");
        sb.append("| Files | ").append(String.join(", ", files)).append(" |\n");
        sb.append("| fro, date | ").append(from != null ? from.toLocalDate() : "-").append(" |\n");
        sb.append("| to date | ").append(to != null ? to.toLocalDate() : "-").append(" |\n");
        sb.append("| Total requests | ").append(stats.getTotalRequests()).append(" |\n");
        sb.append("| Average response size | ").append(String.format("%.2f", stats.getAverageSize())).append("b |\n");
        sb.append("| percentil response size | ").append(String.format("%.2f", stats.getPercentilSize())).append("b |\n");
        sb.append("\n");

        sb.append("Requested Resources\n\n");
        sb.append("| Resource | Count |\n");
        sb.append("|---|---|\n");
        stats.getResourceCounts().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> sb.append("| ").append(e.getKey()).append(" | ").append(e.getValue()).append(" |\n"));
        sb.append("\n");

        sb.append("Response Codes\n\n");
        sb.append("| Code | Name | Count |\n");
        sb.append("|---|---|---|\n");
        stats.getCodeCounts().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> sb.append("| ").append(e.getKey())
                        .append(" | ").append(getCodeName(e.getKey()))
                        .append(" | ").append(e.getValue()).append(" |\n"));
        sb.append("\n");

        sb.append("Requests by Date\n\n");
        sb.append("| Date | Weekday | Count | Percent |\n");
        sb.append("|---|---|---|---|\n");
        stats.getDateCounts().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    double pct = stats.getTotalRequests() == 0 ? 0
                            : (e.getValue() / (double) stats.getTotalRequests()) * 100;
                    String day = e.getKey().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                    sb.append("| ").append(e.getKey())
                            .append(" | ").append(day)
                            .append(" | ").append(e.getValue())
                            .append(" | ").append(String.format("%.2f", pct)).append("% |\n");
                });

        return sb.toString();
    }
    private String getCodeName(int code) {
        return switch (code) {
            case 200 -> "Ok";
            case 201 -> "Created";
            case 204 -> "No Content";
            case 301 -> "Moved Permanently";
            case 302 -> "Found";
            case 304 -> "Not Modified";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            case 500 -> "Internal Server Error";
            case 502 -> "Bad Gateway";
            case 503 -> "Service Unavailable";
            default -> "Unknown";
        };
    }
}
