package org.example.model;

public class FileStats {
    private String extension;
    private int fileCount;
    private long totalSize;
    private int totalLines;
    private int nonEmptyLines;
    private int commentLines;

    public FileStats(String extension) {
        this.extension = extension;
    }

    public void addFileStats(int lines, int nonEmpty, int comments, long size) {
        this.fileCount++;
        this.totalSize += size;
        this.totalLines += lines;
        this.nonEmptyLines += nonEmpty;
        this.commentLines += comments;
    }

    public void merge(FileStats other) {
        this.fileCount += other.fileCount;
        this.totalSize += other.totalSize;
        this.totalLines += other.totalLines;
        this.nonEmptyLines += other.nonEmptyLines;
        this.commentLines += other.commentLines;
    }

    public String getExtension() { return extension; }
    public int getFileCount() { return fileCount; }
    public long getTotalSize() { return totalSize; }
    public int getTotalLines() { return totalLines; }
    public int getNonEmptyLines() { return nonEmptyLines; }
    public int getCommentLines() { return commentLines; }
}
