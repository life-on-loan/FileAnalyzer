package org.example;

import org.example.analyzer.comment.CommentAnalyzer;
import org.example.analyzer.comment.JavaCommentAnalyzer;
import org.example.analyzer.comment.BashCommentAnalyzer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class CommentAnalyzerTest {

    @Test
    void testJavaCommentAnalyzer() {
        CommentAnalyzer analyzer = new JavaCommentAnalyzer();

        assertTrue(analyzer.isCommentLine("// comment"));
        assertTrue(analyzer.isCommentLine("    // also a comment"));
        assertTrue(analyzer.isCommentLine("/* comment */"));
        assertTrue(analyzer.isCommentLine("/** comment */"));

        assertFalse(analyzer.isCommentLine(" * not comment line"));
        assertFalse(analyzer.isCommentLine("/* not comment line"));
        assertFalse(analyzer.isCommentLine("System.out.println(\"// not comment\")"));
        assertFalse(analyzer.isCommentLine("code(); // after code"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "# comment",
            "    # also a comment",
            "#config value",
            "#!/bin/bash"
    })
    void testBashCommentAnalyzer_ValidComments(String line) {
        CommentAnalyzer analyzer = new BashCommentAnalyzer();
        assertTrue(analyzer.isCommentLine(line));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "echo \"# not comment\"",
            "code # after code",
            "variable=value#nocomment",
            "normal text"
    })
    void testBashCommentAnalyzer_InvalidComments(String line) {
        CommentAnalyzer analyzer = new BashCommentAnalyzer();
        assertFalse(analyzer.isCommentLine(line));
    }
}