package com.logs;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


public class LogFileThread implements Runnable {


    private final Path filePath;
    private final List<LogEntry> sharedList;


    public LogFileThread(Path filePath, List<LogEntry> sharedList) {
        this.filePath = filePath;
        this.sharedList = sharedList;
    }


    @Override
    public void run() {
        try {
            List<LogEntry> list = Files.lines(filePath)
                    .map(LogParser::parseLogLine)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());


            sharedList.addAll(list);


        } catch (IOException e) {
            System.out.println("Erreur lecture : " + filePath);
        }
    }
}