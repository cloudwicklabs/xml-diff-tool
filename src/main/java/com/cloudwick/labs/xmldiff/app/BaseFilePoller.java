package com.cloudwick.labs.xmldiff.app;

import com.cloudwick.labs.xmldiff.DiffCheckException;
import com.cloudwick.labs.xmldiff.DiffChecker;
import com.cloudwick.labs.xmldiff.DiffTask;
import com.cloudwick.labs.xmldiff.ReportWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xmlunit.diff.Difference;

import java.util.List;

public abstract class BaseFilePoller {

    private static final Logger log = LoggerFactory.getLogger(BaseFilePoller.class);

    protected final DiffChecker diffChecker;
    protected final ReportWriter reportWriter;

    protected BaseFilePoller(DiffChecker diffChecker, ReportWriter reportWriter) {
        this.diffChecker = diffChecker;
        this.reportWriter = reportWriter;
    }

    protected abstract List<DiffTask> buildTasks();

    protected void onSuccess(DiffTask task) {}

    protected void onError(DiffTask task, Exception e) {}

    public void poll() {
        List<DiffTask> tasks = buildTasks();
        log.info("Running {} diff task(s)", tasks.size());
        for (DiffTask task : tasks) {
            try {
                List<Difference> differences = diffChecker.findDifferences(task);
                reportWriter.report(task, differences);
                log.info("Task [{}]: {} difference(s) found", task.getId(), differences.size());
                onSuccess(task);
            } catch (DiffCheckException | IllegalArgumentException e) {
                log.error("Task [{}] failed: {}", task.getId(), e.getMessage(), e);
                onError(task, e);
            }
        }
    }
}
