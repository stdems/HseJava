package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class HttpClient {
    public String get(String url) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        HttpResponse response = executeRequest(conn);
        return processResponse(response);
    }

    public String post(String url, String jsonBody) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        try (OutputStream os = conn.getOutputStream()) {
            os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
        }
        HttpResponse response = executeRequest(conn);
        return processResponse(response);
    }

    HttpResponse executeRequest(HttpURLConnection conn) throws IOException {
        int statusCode = conn.getResponseCode();
        java.io.InputStream stream = statusCode == 200 ? conn.getInputStream() : conn.getErrorStream();
        String body;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            body = reader.lines().collect(Collectors.joining("\n"));
        }
        return new HttpResponse(statusCode, body);
    }

    public String processResponse(HttpResponse response) throws IOException {
        if (response.statusCode() == 200) {
            return response.body();
        }
        throw new IOException("HTTP error " + response.statusCode() + ": " + response.body());
    }

    public String buildUrl(String base, String path) {
        return base + path;
    }
}
