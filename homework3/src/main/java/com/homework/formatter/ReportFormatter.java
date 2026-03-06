package com.homework.formatter;

import com.homework.LogStats;

import java.time.LocalDateTime;
import java.util.List;

public interface ReportFormatter {
    String format(LogStats stats, List<String> files, LocalDateTime from, LocalDateTime to);
}
