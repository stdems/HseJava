package com.homework;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParser {
    private static final Pattern PATTERN = Pattern.compile(
        "^(\\S+) - (\\S+) \\[(.+?)\\] \"(\\S+) (\\S+) (\\S+)\" (\\d{3}) (\\d+) \"(.+?)\" \"(.+?)\"$"
    );

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern(
        "dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH
    );

    public static LogEntry parse(String line) {
        try {
            Matcher m = PATTERN.matcher(line);
            if (!m.matches()) {
                System.err.println("WARN: skipping line: " + line);
                return null;
            }
            return new LogEntry(
                m.group(1),
                m.group(2),
                ZonedDateTime.parse(m.group(3), FMT).toLocalDateTime(),
                m.group(4),
                m.group(5),
                m.group(6),
                Integer.parseInt(m.group(7)),
                Long.parseLong(m.group(8)),
                m.group(9),
                m.group(10)
            );
        } catch (Exception e) {
            System.err.println("WARN: skipping line: " + line);
            return null;
        }
    }
}
