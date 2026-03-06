package com.homework;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LogParserTest {
    @Test
    public void testValidLine() {
        String line = "93.180.71.3 - - [17/May/2015:08:05:32 +0000] "
            + "\"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3\"";

        LogEntry entry = LogParser.parse(line);

        assertNotNull(entry);
        assertEquals("93.180.71.3", entry.ip());
        assertEquals("/downloads/product_1", entry.resource());
        assertEquals(304, entry.status());
        assertEquals(0, entry.bodySize());
    }

    @Test
    public void testInvalidLine() {
        assertNull(LogParser.parse("marat privet"));
    }

    @Test
    public void testAnotherValidLine() {
        String line = "10.0.0.1 - user [01/Jan/2024:12:00:00 +0000] "
            + "\"POST /api/v1/data HTTP/1.1\" 200 4096 \"http://example.com\" \"Mozilla/5.0\"";

        LogEntry entry = LogParser.parse(line);

        assertNotNull(entry);
        assertEquals("10.0.0.1", entry.ip());
        assertEquals(200, entry.status());
        assertEquals(4096, entry.bodySize());
    }
}
