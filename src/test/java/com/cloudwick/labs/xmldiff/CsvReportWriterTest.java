package com.cloudwick.labs.xmldiff;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CsvReportWriterTest {

    @Test
    void noDifferences_writesHeaderOnly(@TempDir Path tempDir) throws Exception {
        CsvReportWriter writer = new CsvReportWriter(tempDir.toString());
        DiffTask task = new DiffTask("job-001",
                tempDir.resolve("a.xml"), tempDir.resolve("b.xml"));

        writer.report(task, Collections.emptyList());

        Path report = tempDir.resolve("job-001-report.csv");
        assertThat(report).exists();
        assertThat(Files.readAllLines(report))
                .hasSize(1)
                .first().asString()
                .startsWith("task_id,result,xpath_control,xpath_test,comparison_type");
    }

    @Test
    void withDifferences_writesOneRowPerDifference(@TempDir Path tempDir) throws Exception {
        CsvReportWriter writer = new CsvReportWriter(tempDir.toString());

        DiffChecker checker = new DiffChecker();
        Path control = writeXml(tempDir, "c.xml", "<r><v>1</v></r>");
        Path test    = writeXml(tempDir, "t.xml", "<r><v>2</v></r>");
        DiffTask task = new DiffTask("job-002", control, test);
        List<org.xmlunit.diff.Difference> differences = checker.findDifferences(task);

        writer.report(task, differences);

        Path report = tempDir.resolve("job-002-report.csv");
        List<String> lines = Files.readAllLines(report);
        assertThat(lines).hasSizeGreaterThan(1);
        assertThat(lines.get(0)).startsWith("task_id");
        assertThat(lines.get(1)).startsWith("job-002");
    }

    @Test
    void outputDirCreatedIfAbsent(@TempDir Path tempDir) {
        Path nested = tempDir.resolve("a").resolve("b").resolve("c");
        CsvReportWriter writer = new CsvReportWriter(nested.toString());
        DiffTask task = new DiffTask("x", tempDir.resolve("x.xml"), tempDir.resolve("y.xml"));

        writer.report(task, Collections.emptyList());

        assertThat(nested.resolve("x-report.csv")).exists();
    }

    private Path writeXml(Path dir, String name, String content) throws Exception {
        Path file = dir.resolve(name);
        Files.writeString(file, content);
        return file;
    }
}
