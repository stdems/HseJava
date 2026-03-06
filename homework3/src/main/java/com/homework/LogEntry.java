package com.homework;

import java.time.LocalDateTime;

public record LogEntry(
    String ip,
    String user,
    LocalDateTime time,
    String method,
    String resource,
    String protocol,
    int status,
    long bodySize,
    String referer,
    String userAgent
) {}
