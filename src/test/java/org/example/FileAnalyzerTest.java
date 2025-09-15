package org.example;

import org.example.config.AppConfig;
import org.example.analyzer.FileAnalyzer;
import org.example.model.FileStats;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class FileAnalyzerTest {

    @TempDir
    Path tempDir;

    @Test
    void testAnalyzeFile_NonExistentFile_ThrowsException() {
        String[] args = {"test\\path"};
        AppConfig config = AppConfig.parse(args);

        FileAnalyzer analyzer = new FileAnalyzer(config);
        assertThrows(Exception.class, () ->
                analyzer.analyzeFile(Path.of("nonexistent.txt")));
    }

    @Test
    void testAnalyzeFile_EmptyFile() throws Exception {
        Path emptyFile = tempDir.resolve("empty.txt");
        Files.createFile(emptyFile);
        String[] args = {tempDir.toString()};
        AppConfig config = AppConfig.parse(args);
        FileAnalyzer analyzer = new FileAnalyzer(config);
        FileStats result = analyzer.analyzeFile(emptyFile);

        assertNotNull(result);
        assertEquals(0, result.getTotalLines());
        assertEquals(0, result.getNonEmptyLines());
        assertEquals(0, result.getCommentLines());
    }

    @Test
    void testAnalyzeFile_ExcludedExtension_ReturnsNull() throws Exception {
        Path logFile = tempDir.resolve("test.log");
        Files.write(logFile, "line1\nline2".getBytes());
        String[] args = {tempDir.toString(), "--exclude-ext=log"};
        AppConfig config = AppConfig.parse(args);

        FileAnalyzer analyzer = new FileAnalyzer(config);
        assertNull(analyzer.analyzeFile(logFile));
    }

    @Test
    void testAnalyzeFile_WithEmptyLines() throws Exception {
        Path javaFile = tempDir.resolve("Test.java");
        String content = "// comment\n\npublic class Test {\n    \n    // another comment\n}";
        Files.write(javaFile, content.getBytes());
        String[] args = {tempDir.toString()};
        AppConfig config = AppConfig.parse(args);
        FileAnalyzer analyzer = new FileAnalyzer(config);
        FileStats result = analyzer.analyzeFile(javaFile);

        assertNotNull(result);
        assertEquals(6, result.getTotalLines());
        assertEquals(4, result.getNonEmptyLines()); // строки 2 и 4 пустые
        assertEquals(2, result.getCommentLines());
    }

    @Test
    void testAnalyzeFile_NoExtension() throws Exception {
        Path noExtFile = tempDir.resolve("file_without_extension");
        Files.write(noExtFile, "line1\nline2".getBytes());
        String[] args = {tempDir.toString()};
        AppConfig config = AppConfig.parse(args);
        FileAnalyzer analyzer = new FileAnalyzer(config);
        FileStats result = analyzer.analyzeFile(noExtFile);

        assertNotNull(result);
        assertEquals("no_extension", result.getExtension());
        assertEquals(2, result.getTotalLines());
    }

    @Test
    void testAnalyzeFile_BashScriptWithEmptyLines() throws Exception {
        Path shFile = tempDir.resolve("script.bash");
        String content = "#!/bin/bash\n\n# This is a comment\necho \"Hello\"\n\n# Another comment";
        Files.write(shFile, content.getBytes());
        String[] args = {tempDir.toString()};
        AppConfig config = AppConfig.parse(args);
        FileAnalyzer analyzer = new FileAnalyzer(config);
        FileStats result = analyzer.analyzeFile(shFile);

        assertNotNull(result);
        assertEquals("bash", result.getExtension());
        assertEquals(6, result.getTotalLines());
        assertEquals(4, result.getNonEmptyLines()); // непустые: 1, 3, 4, 6
        assertEquals(3, result.getCommentLines());
    }
}