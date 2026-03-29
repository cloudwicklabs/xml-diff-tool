package com.cloudwick.labs.xmldiff;

import com.cloudwick.labs.xmldiff.app.FileSystemFilePoller;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = com.cloudwick.labs.xmldiff.app.XmlDiffApplication.class,
        properties = "xml.diff.poll-interval-ms=3600000"
)
class StandaloneIntegrationTest {

    @TempDir
    static Path sharedTempDir;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("xml.diff.watch-dir", () -> sharedTempDir.resolve("input").toString());
        registry.add("xml.diff.output-dir", () -> sharedTempDir.resolve("output").toString());
    }

    @Autowired
    private FileSystemFilePoller poller;

    @Test
    void fullCycle_identicalPair_producesEmptyReport() throws Exception {
        Path inputDir = sharedTempDir.resolve("input");
        Files.createDirectories(inputDir);
        Files.writeString(inputDir.resolve("job-it.control.xml"),
                "<?xml version=\"1.0\"?><record><value>42</value></record>");
        Files.writeString(inputDir.resolve("job-it.test.xml"),
                "<?xml version=\"1.0\"?><record><value>42</value></record>");

        poller.scheduledPoll();

        Path report = sharedTempDir.resolve("output").resolve("job-it-report.csv");
        assertThat(report).exists();
        List<String> lines = Files.readAllLines(report);
        assertThat(lines).hasSize(1);
        assertThat(lines.get(0)).startsWith("task_id");
    }

    @Test
    void fullCycle_differentPair_producesPopulatedReport() throws Exception {
        Path inputDir = sharedTempDir.resolve("input");
        Files.createDirectories(inputDir);
        Files.writeString(inputDir.resolve("job-diff.control.xml"),
                "<?xml version=\"1.0\"?><record><value>1</value></record>");
        Files.writeString(inputDir.resolve("job-diff.test.xml"),
                "<?xml version=\"1.0\"?><record><value>2</value></record>");

        poller.scheduledPoll();

        Path report = sharedTempDir.resolve("output").resolve("job-diff-report.csv");
        assertThat(report).exists();
        List<String> lines = Files.readAllLines(report);
        assertThat(lines).hasSizeGreaterThan(1);
    }
}
