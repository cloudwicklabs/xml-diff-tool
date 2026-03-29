package com.cloudwick.labs.xmldiff;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.xmlunit.diff.Difference;

import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiffCheckerTest {

    private final DiffChecker checker = new DiffChecker();

    @Test
    void identicalFiles_returnsNoDifferences() throws Exception {
        DiffTask task = taskFrom("identical");
        List<Difference> differences = checker.findDifferences(task);
        assertThat(differences).isEmpty();
    }

    @Test
    void changedValue_returnsDifferences() throws Exception {
        DiffTask task = taskFrom("changed-value");
        List<Difference> differences = checker.findDifferences(task);
        assertThat(differences).isNotEmpty();
    }

    @Test
    void missingElement_returnsDifferences() throws Exception {
        DiffTask task = taskFrom("missing-element");
        List<Difference> differences = checker.findDifferences(task);
        assertThat(differences).isNotEmpty();
    }

    @Test
    void malformedControlXml_throwsDiffCheckException() throws Exception {
        DiffTask task = taskFrom("malformed");
        assertThatThrownBy(() -> checker.findDifferences(task))
                .isInstanceOf(DiffCheckException.class)
                .hasMessageContaining("Failed to compare task");
    }

    @Test
    void missingControlFile_throwsIllegalArgumentException(@TempDir Path tempDir) {
        Path missing = tempDir.resolve("ghost.control.xml");
        Path test = tempDir.resolve("ghost.test.xml");
        DiffTask task = new DiffTask("ghost", missing, test);
        assertThatThrownBy(() -> checker.findDifferences(task))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Control file not found");
    }

    @Test
    void missingTestFile_throwsIllegalArgumentException(@TempDir Path tempDir) throws IOException {
        Path control = tempDir.resolve("ghost.control.xml");
        Files.writeString(control, "<r/>");
        Path missing = tempDir.resolve("ghost.test.xml");
        DiffTask task = new DiffTask("ghost", control, missing);
        assertThatThrownBy(() -> checker.findDifferences(task))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Test file not found");
    }

    private DiffTask taskFrom(String fixture) throws URISyntaxException {
        Path control = fixtureFile(fixture, "sample.control.xml");
        Path test    = fixtureFile(fixture, "sample.test.xml");
        return new DiffTask(fixture, control, test);
    }

    private Path fixtureFile(String fixture, String filename) throws URISyntaxException {
        URL url = getClass().getClassLoader()
                .getResource("fixtures/" + fixture + "/" + filename);
        return Paths.get(url.toURI());
    }
}
