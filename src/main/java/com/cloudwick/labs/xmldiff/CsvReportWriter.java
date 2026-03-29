package com.cloudwick.labs.xmldiff;

import org.xmlunit.diff.Difference;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class CsvReportWriter implements ReportWriter {

    private final Path outputDir;

    public CsvReportWriter(String outputDir) {
        this.outputDir = Paths.get(outputDir);
    }

    @Override
    public void report(DiffTask task, List<Difference> differences) {
        Path reportFile = outputDir.resolve(task.getId() + "-report.csv");
        try {
            Files.createDirectories(outputDir);
            try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(
                    reportFile, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING))) {
                writer.println("task_id,result,xpath_control,xpath_test,comparison_type");
                for (Difference diff : differences) {
                    writer.printf("%s,%s,%s,%s,%s%n",
                            escapeCsv(task.getId()),
                            diff.getResult(),
                            escapeCsv(String.valueOf(diff.getComparison().getControlDetails().getXPath())),
                            escapeCsv(String.valueOf(diff.getComparison().getTestDetails().getXPath())),
                            diff.getComparison().getType());
                }
            }
        } catch (IOException e) {
            throw new DiffCheckException("Failed to write report for task [" + task.getId() + "]", e);
        }
    }

    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
