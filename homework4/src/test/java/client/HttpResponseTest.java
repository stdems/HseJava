package client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

public class HttpResponseTest {
    private HttpClient client;

    @BeforeEach
    void setUp() {
        client = new HttpClient();
    }

    @Test
    void processResponseReturnsBodyOn200() throws IOException {
        String result = client.processResponse(new HttpResponse(200, "test body"));
        assertEquals("test body", result);
    }

    @Test
    void processResponseThrowsOn404() {
        assertThrows(IOException.class, () ->
                client.processResponse(new HttpResponse(404, "not found")));
    }

    @Test
    void processResponseThrowsOn500() {
        assertThrows(IOException.class, () ->
                client.processResponse(new HttpResponse(500, "internal server error")));
    }

    @Test
    void buildUrlCombinesBaseAndPath() {
        String url = client.buildUrl("https://api.spacexdata.com", "/v5/launches");
        assertEquals("https://api.spacexdata.com/v5/launches", url);
    }
}
