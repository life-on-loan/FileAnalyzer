package org.example.analyzer;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import org.example.analyzer.comment.BashCommentAnalyzer;
import org.example.analyzer.comment.CommentAnalyzer;
import org.example.analyzer.comment.JavaCommentAnalyzer;
import org.example.config.AppConfig;
import org.example.model.FileStats;

public class FileAnalyzer {
    private final AppConfig config;
    private final Set<String> supportedExtensions;

    public FileAnalyzer(AppConfig config) {
        this.config = config;
        this.supportedExtensions = new HashSet<>();
        this.supportedExtensions.add("java");
        this.supportedExtensions.add("bash");
    }

    public FileStats analyzeFile(Path filePath) throws IOException {
        String fileName = filePath.getFileName().toString();
        int dotIndex = fileName.lastIndexOf('.');
        String extension = dotIndex > 0 ? fileName.substring(dotIndex + 1) : "no_extension";
        if (!config.getIncludeExt().isEmpty() && !config.getIncludeExt().contains(extension)) {
            return null;
        }
        if (config.getExcludeExt().contains(extension)) {
            return null;
        }
        CommentAnalyzer commentAnalyzer = createCommentAnalyzer(extension);
        FileStats stats = new FileStats(extension);
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            int lines = 0;
            int nonEmpty = 0;
            int comments = 0;
            while ((line = reader.readLine()) != null) {
                lines++;
                if (!line.trim().isEmpty()) {
                    nonEmpty++;
                }
                if (commentAnalyzer.isCommentLine(line)) {
                    comments++;
                }
            }
            long size = Files.size(filePath);
            stats.addFileStats(lines, nonEmpty, comments, size);
        }
        return stats;
    }

    private CommentAnalyzer createCommentAnalyzer(String extension) {
        if (!supportedExtensions.contains(extension.toLowerCase())) {
            return line -> false;
        }
        switch (extension.toLowerCase()) {
            case "java":
                return new JavaCommentAnalyzer();
            case "bash":
                return new BashCommentAnalyzer();
            default:
                return line -> false;
        }
    }
}
