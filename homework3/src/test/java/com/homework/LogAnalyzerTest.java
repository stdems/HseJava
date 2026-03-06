package com.homework;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class LogAnalyzerTest {
    private static final String LINE_JAN1 =
        "93.180.71.3 - - [01/Jan/2024:08:00:00 +0000] \"GET /index.html HTTP/1.1\" 200 1024 \"-\" \"Mozilla/5.0\"";
    private static final String LINE_JAN15 =
        "10.0.0.1 - - [15/Jan/2024:10:00:00 +0000] \"GET /page HTTP/1.1\" 200 512 \"-\" \"curl/7.68\"";
    private static final String LINE_FEB1 =
        "192.168.1.1 - - [01/Feb/2024:12:00:00 +0000] \"POST /api HTTP/1.1\" 404 256 \"-\" \"HTTPie\"";
    private static final String INVALID =
        "marat privet";

    private Path tempFile;

    @BeforeEach
    public void setUp() throws Exception {
        tempFile = Files.createTempFile("test", ".log");
    }

    @AfterEach
    public void tearDown() throws Exception {
        Files.deleteIfExists(tempFile);
    }

    @Test
    public void testThreeValidLines() throws Exception {
        Files.writeString(tempFile, LINE_JAN1 + "\n" + LINE_JAN15 + "\n" + LINE_FEB1 + "\n");

        LogStats stats = LogAnalyzer.analyze(List.of(tempFile.toString()), null, null);

        assertEquals(3, stats.getTotalRequests());
    }

    @Test
    public void testSkipsInvalidLine() throws Exception {
        Files.writeString(tempFile, LINE_JAN1 + "\n" + INVALID + "\n");

        LogStats stats = LogAnalyzer.analyze(List.of(tempFile.toString()), null, null);

        assertEquals(1, stats.getTotalRequests());
    }

    @Test
    public void testDateFilter() throws Exception {
        Files.writeString(tempFile, LINE_JAN1 + "\n" + LINE_JAN15 + "\n" + LINE_FEB1 + "\n");

        LocalDateTime from = LocalDateTime.of(2024, 1, 10, 0, 0);
        LocalDateTime to = LocalDateTime.of(2024, 1, 20, 0, 0);
        LogStats stats = LogAnalyzer.analyze(List.of(tempFile.toString()), from, to);

        assertEquals(1, stats.getTotalRequests());
    }
}
