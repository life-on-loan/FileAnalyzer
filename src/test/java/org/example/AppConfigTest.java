package org.example;

import org.example.config.AppConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {

    @Test
    void testParse_ValidArguments() {
        String[] args = {"test\\path", "--recursive", "--max-depth=3", "--thread=4"};
        AppConfig config = AppConfig.parse(args);

        assertEquals("test\\path", config.getPath().toString());
        assertTrue(config.isRecursive());
        assertEquals(3, config.getMaxDepth());
        assertEquals(4, config.getThreads());
    }

    @Test
    void testParse_NoArguments_ThrowsException() {
        String[] args = {};
        assertThrows(IllegalArgumentException.class, () -> AppConfig.parse(args));
    }

    @Test
    void testParse_NullArguments_ThrowsException() {
        assertThrows(NullPointerException.class, () -> AppConfig.parse(null));
    }

    @Test
    void testParse_EmptyPath_ThrowsException() {
        String[] args = {""};
        assertThrows(IllegalArgumentException.class, () -> AppConfig.parse(args));
    }

    @ParameterizedTest
    @ValueSource(strings = {"--max-depth=", "--max-depth=abc", "--max-depth=-1"})
    void testParse_InvalidMaxDepth_ThrowsException(String invalidArg) {
        String[] args = {"test\\path", invalidArg};
        assertThrows(IllegalArgumentException.class, () -> AppConfig.parse(args));
    }

    @ParameterizedTest
    @ValueSource(strings = {"--thread=", "--thread=abc", "--thread=0", "--thread=-5"})
    void testParse_InvalidThreadCount_ThrowsException(String invalidArg) {
        String[] args = {"test\\path", invalidArg};
        assertThrows(IllegalArgumentException.class, () -> AppConfig.parse(args));
    }

    @Test
    void testParse_UnknownArgument_Ignored() {
        String[] args = {"test\\path", "--unknown-arg", "--recursive"};
        AppConfig config = AppConfig.parse(args);
        assertTrue(config.isRecursive());
    }

    @Test
    void testParse_ExtensionFilters() {
        String[] args = {"test\\path", "--include-ext=java,txt", "--exclude-ext=log,tmp"};
        AppConfig config = AppConfig.parse(args);

        assertEquals(Set.of("java", "txt"), config.getIncludeExt());
        assertEquals(Set.of("log", "tmp"), config.getExcludeExt());
    }

    @Test
    void testParse_EmptyExtensionLists() {
        String[] args = {"test\\path", "--include-ext=", "--exclude-ext=,"};
        AppConfig config = AppConfig.parse(args);

        assertTrue(config.getIncludeExt().isEmpty());
        assertTrue(config.getExcludeExt().isEmpty());
    }
}