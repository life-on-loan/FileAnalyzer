package org.example;

import org.example.config.AppConfig;
import org.example.service.FileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class FileServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void testGetFiles_NonExistentDirectory_ThrowsException() {
        String[] args = {"non\\existent\\path"};
        AppConfig config = AppConfig.parse(args);
        FileService fileService = new FileService(config);
        assertThrows(Exception.class, fileService::getFiles);
    }

    @Test
    void testGetFiles_FileInsteadOfDirectory_ThrowsException() throws Exception {
        Path testFile = tempDir.resolve("test.txt");
        Files.write(testFile, "content".getBytes());
        String[] args = {testFile.toString()};
        AppConfig config = AppConfig.parse(args);
        FileService fileService = new FileService(config);
        assertThrows(Exception.class, fileService::getFiles);
    }

    @Test
    void testGetFiles_EmptyDirectory_ReturnsEmptyList() throws Exception {
        String[] args = {tempDir.toString()};
        AppConfig config = AppConfig.parse(args);
        FileService fileService = new FileService(config);
        List<Path> files = fileService.getFiles();
        assertTrue(files.isEmpty());
    }

    @Test
    void testGetFiles_RecursiveWithMaxDepth() throws Exception {
        Path subDir = Files.createDirectory(tempDir.resolve("subdir"));
        Path subSubDir = Files.createDirectory(subDir.resolve("subsubdir"));
        Files.createFile(tempDir.resolve("file1.txt"));
        Files.createFile(subDir.resolve("file2.txt"));
        Files.createFile(subSubDir.resolve("file3.txt"));
        String[] args = {tempDir.toString(), "--recursive", "--max-depth=2"};
        AppConfig config = AppConfig.parse(args);
        FileService fileService = new FileService(config);
        List<Path> files = fileService.getFiles();
        assertEquals(2, files.size()); // Найдены файлы file1.txt и file2.txt, но не замечен file3.txt
    }

    @Test
    void testGetFiles_NonRecursive() throws Exception {
        Path subDir = Files.createDirectory(tempDir.resolve("subdir"));
        Files.createFile(tempDir.resolve("file1.txt"));
        Files.createFile(subDir.resolve("file2.txt"));
        String[] args = {tempDir.toString()}; // без --recursive
        AppConfig config = AppConfig.parse(args);
        FileService fileService = new FileService(config);
        List<Path> files = fileService.getFiles();

        assertEquals(1, files.size()); // Должен найтись файл file1.txt из корневой директории
        assertTrue(files.getFirst().toString().endsWith("file1.txt"));
    }
}