package com.cloudwick.labs.xmldiff;

import org.xmlunit.diff.Difference;

import java.util.List;

public interface ReportWriter {
    void report(DiffTask task, List<Difference> differences);
}
