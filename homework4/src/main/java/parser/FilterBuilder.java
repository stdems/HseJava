package parser;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class FilterBuilder {
    private final Gson gson = new Gson();

    public FilterBuilder() {}

    public String toJson(Object obj) {
        return gson.toJson(obj);
    }

    public String buildSuccessFilter(boolean success) {
        JsonObject query = new JsonObject();
        query.addProperty("success", success);
        JsonObject options = new JsonObject();
        options.addProperty("limit", 250);
        JsonObject body = new JsonObject();
        body.add("query", query);
        body.add("options", options);
        return gson.toJson(body);
    }

    public String buildDateFilter(String from, String to) {
        String fromDateTime = from + "T00:00:00.000Z";
        String toDateTime = to + "T23:59:59.000Z";
        JsonObject dateRange = new JsonObject();
        dateRange.addProperty("$gte", fromDateTime);
        dateRange.addProperty("$lte", toDateTime);
        JsonObject query = new JsonObject();
        query.add("date_utc", dateRange);
        JsonObject options = new JsonObject();
        options.addProperty("limit", 250);
        JsonObject body = new JsonObject();
        body.add("query", query);
        body.add("options", options);
        return gson.toJson(body);
    }
}
