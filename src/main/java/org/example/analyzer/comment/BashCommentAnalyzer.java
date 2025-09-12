package org.example.analyzer.comment;

import java.util.regex.Pattern;

public class BashCommentAnalyzer implements CommentAnalyzer {
    private static final Pattern COMMENT_PATTERN = Pattern.compile("^\\s*#.*");

    @Override
    public boolean isCommentLine(String line) {
        return COMMENT_PATTERN.matcher(line).matches();
    }
}
