package com.logs;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


public class LogParser {


    private static final DateTimeFormatter dtf =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");


    public static LogEntry parseLogLine(String line) {
        if (line == null || line.length() < 50) return null;


        try {
// Timestamp
            LocalDateTime ts = LocalDateTime.parse(line.substring(0, 23), dtf);


// Level
            int start = line.indexOf('[', 24);
            int end = line.indexOf(']', start);
            if (start == -1 || end == -1) return null;
            String level = line.substring(start + 1, end);


// Logger
            int loggerEnd = line.indexOf(" - ", end);
            if (loggerEnd == -1) return null;
            String logger = line.substring(end + 2, loggerEnd).trim();


// Message
            String message = line.substring(loggerEnd + 3).trim();


            return new LogEntry(ts, level, logger, message);


        } catch (DateTimeParseException | IndexOutOfBoundsException e) {
            return null;
        }
    }
}