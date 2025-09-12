package org.example.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.example.config.AppConfig;

public class FileService {
    private final AppConfig config;

    public FileService(AppConfig config) {
        this.config = config;
    }

    public List<Path> getFiles() throws IOException {
        if (!Files.exists(config.getPath())) {
            throw new IOException("Directory does not exist: " + config.getPath());
        }

        if (!Files.isDirectory(config.getPath())) {
            throw new IOException("Path is not a directory: " + config.getPath());
        }
        List<Path> files = new ArrayList<>();
        int maxDepth = config.isRecursive() ? config.getMaxDepth() : 1;
        Files.walk(config.getPath(), maxDepth)
                .filter(Files::isRegularFile)
                .forEach(files::add);
        return files;
    }
}
