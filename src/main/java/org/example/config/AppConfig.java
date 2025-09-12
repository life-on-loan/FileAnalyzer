package org.example.config;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class AppConfig {
    private Path path;
    private boolean recursive = false;
    private int maxDepth = Integer.MAX_VALUE;
    private int threads = 1;
    private Set<String> includeExt = new HashSet<>();
    private Set<String> excludeExt = new HashSet<>();
    private String outputFormat = "plain";

    private AppConfig() {
    }

    public static AppConfig parse(String[] args) {
        AppConfig config = new AppConfig();

        if (args.length == 0) {
            throw new IllegalArgumentException("Path is required");
        }

        String pathStr = args[0];
        if (pathStr == null || pathStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Path must not be empty");
        }

        config.path = Paths.get(pathStr);

        for (int i = 1; i < args.length; i++) {
            String arg = args[i];

            switch (arg) {
                case "--recursive" -> config.recursive = true;
                case String s when s.startsWith("--max-depth=") ->
                        config.maxDepth = parsePositiveInteger(s.substring(12), "--max-depth");
                case String s when s.startsWith("--thread=") ->
                        config.threads = parsePositiveInteger(s.substring(9), "--thread");
                case String s when s.startsWith("--include-ext=") ->{
                    String exts = s.substring(14);
                    if (!exts.trim().isEmpty()) {
                        config.includeExt.addAll(Arrays.stream(exts.split(","))
                                .map(String::trim)
                                .filter(str -> !str.isEmpty())
                                .toList());
                    }
                }
                case String s when s.startsWith("--exclude-ext=") -> {
                    String exts = s.substring(14);
                    if (!exts.trim().isEmpty()) {
                        config.excludeExt.addAll(Arrays.stream(exts.split(","))
                                .map(String::trim)
                                .filter(str -> !str.isEmpty())
                                .toList());
                    }
                }
                case String s when s.startsWith("--output=") ->
                        config.outputFormat = s.substring(9);
                default -> System.err.println("Warning: Unknown option '" + arg + "' will be ignored");
            }
        }

        return config;
    }

    private static int parsePositiveInteger(String value, String paramName) {
        try {
            int result = Integer.parseInt(value);
            if (result <= 0) {
                throw new IllegalArgumentException(paramName + " must be positive, got: " + result);
            }
            return result;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(paramName + " must be a valid integer, got: " + value);
        }
    }

    public Path getPath() {
        return path;
    }

    public boolean isRecursive() {
        return recursive;
    }

    public int getMaxDepth() {
        return maxDepth;
    }

    public int getThreads() {
        return threads;
    }

    public Set<String> getIncludeExt() {
        return includeExt;
    }

    public Set<String> getExcludeExt() {
        return excludeExt;
    }

    public String getOutputFormat() {
        return outputFormat;
    }
}
