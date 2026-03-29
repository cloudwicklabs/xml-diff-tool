package com.cloudwick.labs.xmldiff;

import org.xmlunit.builder.DiffBuilder;

@FunctionalInterface
public interface DiffBuilderCustomizer {
    void customize(DiffBuilder builder);
}
