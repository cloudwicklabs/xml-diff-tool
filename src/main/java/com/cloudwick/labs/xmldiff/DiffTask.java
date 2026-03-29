package com.cloudwick.labs.xmldiff;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class DiffTask {

    private final String id;
    private final Path controlPath;
    private final Path testPath;
    private final Map<String, Object> metadata = new HashMap<>();

    public DiffTask(String id, Path controlPath, Path testPath) {
        this.id = id;
        this.controlPath = controlPath;
        this.testPath = testPath;
    }

    public String getId()                    { return id; }
    public Path getControlPath()             { return controlPath; }
    public Path getTestPath()                { return testPath; }
    public Map<String, Object> getMetadata() { return metadata; }
}
