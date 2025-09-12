package org.example.output;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.example.model.FileStats;

public class OutputFormatter {

    public void output(Map<String, FileStats> stats, String format) {
        switch (format.toLowerCase()) {
            case "xml":
                outputXml(stats);
                break;
            case "json":
                outputJson(stats);
                break;
            default:
                outputPlain(stats);
        }
    }

    public void outputPlain(Map<String, FileStats> stats) {
        System.out.printf("%-10s %-10s %-15s %-15s %-20s %-20s%n",
                "Extension", "Files", "Size (bytes)", "Total Lines", "Non-empty Lines", "Comment Lines");
        System.out.println("-".repeat(90));

        for (FileStats stat : stats.values()) {
            System.out.printf("%-10s %-10d %-15d %-15d %-20d %-20d%n",
                    stat.getExtension(), stat.getFileCount(), stat.getTotalSize(), stat.getTotalLines(),
                    stat.getNonEmptyLines(), stat.getCommentLines());
        }
    }

    public void outputXml(Map<String, FileStats> stats) {
        System.out.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        System.out.println("<fileStatistics>");

        for (FileStats stat : stats.values()) {
            System.out.println("  <extension name=\"" + stat.getExtension() + "\">");
            System.out.println("    <fileCount>" + stat.getFileCount() + "</fileCount>");
            System.out.println("    <totalSize>" + stat.getTotalSize() + "</totalSize>");
            System.out.println("    <totalLines>" + stat.getTotalLines() + "</totalLines>");
            System.out.println("    <nonEmptyLines>" + stat.getNonEmptyLines() + "</nonEmptyLines>");
            System.out.println("    <commentLines>" + stat.getCommentLines() + "</commentLines>");
            System.out.println("  </extension>");
        }

        System.out.println("</fileStatistics>");
    }

    public void outputJson(Map<String, FileStats> stats) {
        System.out.println("{");
        System.out.println("  \"statistics\": [");

        List<FileStats> statsList = new ArrayList<>(stats.values());
        for (int i = 0; i < statsList.size(); i++) {
            FileStats stat = statsList.get(i);
            System.out.println("    {");
            System.out.println("      \"extension\": \"" + stat.getExtension() + "\",");
            System.out.println("      \"fileCount\": " + stat.getFileCount() + ",");
            System.out.println("      \"totalSize\": " + stat.getTotalSize() + ",");
            System.out.println("      \"totalLines\": " + stat.getTotalLines() + ",");
            System.out.println("      \"nonEmptyLines\": " + stat.getNonEmptyLines() + ",");
            System.out.println("      \"commentLines\": " + stat.getCommentLines());
            System.out.print("    }");
            if (i < statsList.size() - 1) {
                System.out.println(",");
            } else {
                System.out.println();
            }
        }

        System.out.println("  ]");
        System.out.println("}");
    }
}
