package com.cloudwick.labs.xmldiff;

import org.springframework.beans.factory.annotation.Autowired;
import org.xmlunit.builder.DiffBuilder;
import org.xmlunit.diff.DefaultNodeMatcher;
import org.xmlunit.diff.Difference;
import org.xmlunit.diff.ElementSelectors;

import javax.xml.transform.stream.StreamSource;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class DiffChecker {

    private final DiffBuilderCustomizer customizer;

    public DiffChecker() {
        this(null);
    }

    @Autowired(required = false)
    public DiffChecker(DiffBuilderCustomizer customizer) {
        this.customizer = (customizer != null) ? customizer : builder -> builder
                .ignoreWhitespace()
                .normalizeWhitespace()
                .withNodeMatcher(new DefaultNodeMatcher(ElementSelectors.byNameAndAllAttributes));
    }

    public List<Difference> findDifferences(DiffTask task) {
        if (!Files.exists(task.getControlPath())) {
            throw new IllegalArgumentException("Control file not found: " + task.getControlPath());
        }
        if (!Files.exists(task.getTestPath())) {
            throw new IllegalArgumentException("Test file not found: " + task.getTestPath());
        }

        try {
            DiffBuilder builder = DiffBuilder
                    .compare(new StreamSource(task.getControlPath().toFile()))
                    .withTest(new StreamSource(task.getTestPath().toFile()));
            customizer.customize(builder);

            List<Difference> differences = new ArrayList<>();
            builder.build().getDifferences().forEach(differences::add);
            return differences;

        } catch (DiffCheckException e) {
            throw e;
        } catch (Exception e) {
            throw new DiffCheckException("Failed to compare task [" + task.getId() + "]", e);
        }
    }
}
