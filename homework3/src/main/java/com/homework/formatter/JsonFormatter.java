package com.homework.formatter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.homework.LogStats;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class JsonFormatter implements ReportFormatter {
    @Override
    public String format(LogStats stats, List<String> files, LocalDateTime from, LocalDateTime to) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            ObjectNode root = mapper.createObjectNode();

            ArrayNode filesArray = root.putArray("files");
            files.forEach(filesArray::add);

            root.put("totalRequestsCount", stats.getTotalRequests());

            ObjectNode sizeNode = root.putObject("responseSizeInBytes");
            sizeNode.put("average", Math.round(stats.getAverageSize() * 100.0) / 100.0);
            sizeNode.put("max", Math.round((double) stats.getMaxSize() * 100.0) / 100.0);
            sizeNode.put("percentil", Math.round(stats.getPercentilSize() * 100.0) / 100.0);

            ArrayNode resourcesArray = root.putArray("resources");
            stats.getResourceCounts().entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(10)
                .forEach(e -> {
                    ObjectNode r = resourcesArray.addObject();
                    r.put("resource", e.getKey());
                    r.put("totalRequestsCount", e.getValue());
                });

            ArrayNode codesArray = root.putArray("responseCodes");
            stats.getCodeCounts().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    ObjectNode c = codesArray.addObject();
                    c.put("code", e.getKey());
                    c.put("totalResponsesCount", e.getValue());
                });

            ArrayNode datesArray = root.putArray("requestsPerDate");
            stats.getDateCounts().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    ObjectNode d = datesArray.addObject();
                    d.put("date", e.getKey().toString());
                    String day = e.getKey().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                    d.put("weekday", day);
                    d.put("totalRequestsCount", e.getValue());
                    double pct = stats.getTotalRequests() == 0 ? 0
                        : (e.getValue() / (double) stats.getTotalRequests()) * 100;
                    d.put("totalRequestsPercentage", Math.round(pct * 100.0) / 100.0);
                });

            return mapper.writeValueAsString(root);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
