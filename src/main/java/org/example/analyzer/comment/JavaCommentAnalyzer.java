package org.example.analyzer.comment;

import java.util.regex.Pattern;

public class JavaCommentAnalyzer implements CommentAnalyzer {
    private static final Pattern COMMENT_PATTERN =
            Pattern.compile("^\\s*(//.*|/\\*{1,2}.*?\\*/)");

    @Override
    public boolean isCommentLine(String line) {
        return COMMENT_PATTERN.matcher(line).matches();
    }
}
