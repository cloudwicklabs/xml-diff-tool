package com.cloudwick.labs.xmldiff.app;

import com.cloudwick.labs.xmldiff.DiffCheckException;
import com.cloudwick.labs.xmldiff.DiffChecker;
import com.cloudwick.labs.xmldiff.DiffTask;
import com.cloudwick.labs.xmldiff.ReportWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class FileSystemFilePoller extends BaseFilePoller {

    private static final Logger log = LoggerFactory.getLogger(FileSystemFilePoller.class);

    private final Path watchDir;
    private final Path archiveDir;
    private final Path errorDir;

    public FileSystemFilePoller(
            DiffChecker diffChecker,
            ReportWriter reportWriter,
            @Value("${xml.diff.watch-dir:./input}") String watchDir,
            @Value("${xml.diff.output-dir:./output}") String outputDir) {
        super(diffChecker, reportWriter);
        this.watchDir   = Paths.get(watchDir);
        this.archiveDir = Paths.get(outputDir).resolve("archive");
        this.errorDir   = Paths.get(outputDir).resolve("error");
    }

    @Scheduled(fixedDelayString = "${xml.diff.poll-interval-ms:60000}")
    public void scheduledPoll() {
        poll();
    }

    @Override
    protected List<DiffTask> buildTasks() {
        if (!Files.isDirectory(watchDir)) {
            return Collections.emptyList();
        }
        List<DiffTask> tasks = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(watchDir, "*.control.xml")) {
            for (Path controlFile : stream) {
                String baseName = controlFile.getFileName().toString()
                        .replace(".control.xml", "");
                Path testFile = watchDir.resolve(baseName + ".test.xml");
                if (Files.exists(testFile)) {
                    tasks.add(new DiffTask(baseName, controlFile, testFile));
                }
            }
        } catch (IOException e) {
            throw new DiffCheckException("Failed to scan watch directory: " + watchDir, e);
        }
        return tasks;
    }

    @Override
    protected void onSuccess(DiffTask task) {
        moveFiles(task, archiveDir);
    }

    @Override
    protected void onError(DiffTask task, Exception e) {
        moveFiles(task, errorDir);
    }

    private void moveFiles(DiffTask task, Path targetDir) {
        try {
            Files.createDirectories(targetDir);
            Files.move(task.getControlPath(),
                    targetDir.resolve(task.getControlPath().getFileName()),
                    StandardCopyOption.REPLACE_EXISTING);
            Files.move(task.getTestPath(),
                    targetDir.resolve(task.getTestPath().getFileName()),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to move files for task [{}] to {}: {}",
                    task.getId(), targetDir, e.getMessage(), e);
        }
    }
}
