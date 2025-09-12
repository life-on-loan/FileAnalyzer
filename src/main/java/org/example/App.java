package org.example;

import org.example.config.AppConfig;
import org.example.model.FileStats;
import org.example.service.StatsService;

import java.util.Map;

public class App {
    public static void main(String[] args) {
        try {
            AppConfig config = AppConfig.parse(args);
            StatsService statsService = new StatsService(config);
            Map<String, FileStats> stats = statsService.collectStatistics();
            statsService.outputResults(stats);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println("Usage: java -jar target/file-analyzer.jar <path> [--recursive] [--max-depth=<number>] " +
                    "[--thread=<number>] [--include-ext=<ext1,ext2,...>] [--exclude-ext=<ext1,ext2,...>] " +
                    "[--output=<plain,xml,json>]");
            System.exit(1);
        }
    }
}
