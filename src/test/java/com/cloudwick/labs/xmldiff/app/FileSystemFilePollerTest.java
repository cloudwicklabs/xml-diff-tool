package com.cloudwick.labs.xmldiff.app;

import com.cloudwick.labs.xmldiff.DiffChecker;
import com.cloudwick.labs.xmldiff.DiffTask;
import com.cloudwick.labs.xmldiff.ReportWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FileSystemFilePollerTest {

    private final DiffChecker diffChecker = mock(DiffChecker.class);
    private final ReportWriter reportWriter = mock(ReportWriter.class);

    // --- buildTasks ---

    @Test
    void pairedFiles_producesTask(@TempDir Path watchDir, @TempDir Path outputDir) throws Exception {
        Files.writeString(watchDir.resolve("job-001.control.xml"), "<r/>");
        Files.writeString(watchDir.resolve("job-001.test.xml"), "<r/>");

        List<DiffTask> tasks = pollerFor(watchDir, outputDir).buildTasks();

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getId()).isEqualTo("job-001");
    }

    @Test
    void unpairedControlFile_isSkipped(@TempDir Path watchDir, @TempDir Path outputDir) throws Exception {
        Files.writeString(watchDir.resolve("orphan.control.xml"), "<r/>");

        assertThat(pollerFor(watchDir, outputDir).buildTasks()).isEmpty();
    }

    @Test
    void multiplePairs_allProduceTasks(@TempDir Path watchDir, @TempDir Path outputDir) throws Exception {
        for (String id : List.of("a", "b", "c")) {
            Files.writeString(watchDir.resolve(id + ".control.xml"), "<r/>");
            Files.writeString(watchDir.resolve(id + ".test.xml"), "<r/>");
        }

        List<DiffTask> tasks = pollerFor(watchDir, outputDir).buildTasks();

        assertThat(tasks).hasSize(3);
        List<String> ids = new ArrayList<>();
        tasks.forEach(t -> ids.add(t.getId()));
        assertThat(ids).containsExactlyInAnyOrder("a", "b", "c");
    }

    @Test
    void nonExistentWatchDir_returnsEmptyList(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("does-not-exist");
        assertThat(pollerFor(missing, tempDir).buildTasks()).isEmpty();
    }

    // --- archiving ---

    @Test
    void successfulComparison_movesFilesToArchive(@TempDir Path watchDir, @TempDir Path outputDir) throws Exception {
        Path control = Files.writeString(watchDir.resolve("job.control.xml"), "<r><v>1</v></r>");
        Path test    = Files.writeString(watchDir.resolve("job.test.xml"),    "<r><v>1</v></r>");
        when(diffChecker.findDifferences(any())).thenReturn(List.of());

        pollerFor(watchDir, outputDir).scheduledPoll();

        assertThat(outputDir.resolve("archive").resolve("job.control.xml")).exists();
        assertThat(outputDir.resolve("archive").resolve("job.test.xml")).exists();
        assertThat(control).doesNotExist();
        assertThat(test).doesNotExist();
    }

    @Test
    void failedComparison_movesFilesToError(@TempDir Path watchDir, @TempDir Path outputDir) throws Exception {
        Path control = Files.writeString(watchDir.resolve("bad.control.xml"), "<r/>");
        Path test    = Files.writeString(watchDir.resolve("bad.test.xml"),    "<r/>");
        doThrow(new com.cloudwick.labs.xmldiff.DiffCheckException("parse error", new RuntimeException()))
                .when(diffChecker).findDifferences(any());

        pollerFor(watchDir, outputDir).scheduledPoll();

        assertThat(outputDir.resolve("error").resolve("bad.control.xml")).exists();
        assertThat(outputDir.resolve("error").resolve("bad.test.xml")).exists();
        assertThat(control).doesNotExist();
        assertThat(test).doesNotExist();
    }

    // --- helpers ---

    private FileSystemFilePoller pollerFor(Path watchDir, Path outputDir) {
        return new FileSystemFilePoller(diffChecker, reportWriter,
                watchDir.toString(), outputDir.toString());
    }
}
