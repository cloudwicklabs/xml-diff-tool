package com.cloudwick.labs.xmldiff;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
public class XmlDiffAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public DiffChecker diffChecker() {
        return new DiffChecker();
    }

    @Bean
    @ConditionalOnMissingBean
    public ReportWriter reportWriter(@Value("${xml.diff.output-dir:./output}") String outputDir) {
        return new CsvReportWriter(outputDir);
    }
}
