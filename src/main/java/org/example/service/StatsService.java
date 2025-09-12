package org.example.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.example.analyzer.FileAnalyzer;
import org.example.config.AppConfig;
import org.example.model.FileStats;
import org.example.output.OutputFormatter;

public class StatsService {
    private final AppConfig config;
    private final FileService fileService;
    private final FileAnalyzer fileAnalyzer;
    private final OutputFormatter outputFormatter;

    public StatsService(AppConfig config) {
        this.config = config;
        this.fileService = new FileService(config);
        this.fileAnalyzer = new FileAnalyzer(config);
        this.outputFormatter = new OutputFormatter();
    }

    public Map<String, FileStats> collectStatistics() throws IOException, InterruptedException, ExecutionException {
        System.out.println("Scanning directory: " + config.getPath());
        System.out.println("Recursive: " + config.isRecursive());
        System.out.println("Threads: " + config.getThreads());
        List<Path> files = fileService.getFiles();
        System.out.println("Found " + files.size() + " files to analyze");
        return processFiles(files);
    }

    private Map<String, FileStats> processFiles(List<Path> files) throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(config.getThreads());
        Map<String, FileStats> result = new ConcurrentHashMap<>();
        try {
            List<Future<FileStats>> futures = files.stream()
                    .map(file -> executor.submit(() -> analyzeFileSafe(file)))
                    .toList();
            for (Future<FileStats> future : futures) {
                FileStats stats = future.get();
                if (stats != null) {
                    result.merge(stats.getExtension(), stats, (oldStats, newStats) -> {
                        oldStats.merge(newStats);
                        return oldStats;
                    });
                }
            }
        } finally {
            executor.shutdown();
        }
        return result;
    }

    private FileStats analyzeFileSafe(Path file) {
        try {
            return fileAnalyzer.analyzeFile(file);
        } catch (Exception e) {
            System.out.println("Error analyzing file: " + file + " - " + e.getMessage());
            return null;
        }
    }

    public void outputResults(Map<String, FileStats> stats) {
        outputFormatter.output(stats, config.getOutputFormat());
    }
}
