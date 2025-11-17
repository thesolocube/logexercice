package com.logs;


import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;


public class LogAnalyzer {


    public static void main(String[] args) throws IOException, InterruptedException {


        Path folder = Paths.get("logs"); // folder with .log files


// List shared between threads
        List<LogEntry> allEntries = new CopyOnWriteArrayList<>();


// ================= THREADS SIMPLES =================
        System.out.println("=== Threads Simples ===");


        List<Thread> threads = new ArrayList<>();


        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.log")) {
            for (Path file : stream) {
                Thread t = new Thread(new LogFileThread(file, allEntries));
                t.start();
                threads.add(t);
            }
        }


        for (Thread t : threads) t.join();


        printStats(allEntries);


// ================ EXECUTOR SERVICE ==================
        System.out.println("\n=== ExecutorService ===");
        allEntries.clear();


        ExecutorService executor = Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors()
        );


        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.log")) {
            for (Path file : stream) {
                executor.submit(new LogFileThread(file, allEntries));
            }
        }


        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.HOURS);


        printStats(allEntries);
    }


    // ======================= STATS ==========================
    private static void printStats(List<LogEntry> list) {
        System.out.println("Total logs : " + list.size());


        Map<String, Long> byLevel = list.stream()
                .collect(Collectors.groupingBy(LogEntry::getLevel, Collectors.counting()));


        byLevel.forEach((lvl, count) ->
                System.out.println("Niveau " + lvl + " : " + count)
        );


        String bestLogger = list.stream()
                .collect(Collectors.groupingBy(LogEntry::getLogger, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Inconnu");


        System.out.println("Logger le plus actif : " + bestLogger);


        long errorCount = byLevel.getOrDefault("ERROR", 0L);
        System.out.println("Nombre ERROR : " + errorCount);
    }
}