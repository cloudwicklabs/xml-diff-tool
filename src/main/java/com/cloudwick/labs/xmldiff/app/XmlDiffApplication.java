package com.cloudwick.labs.xmldiff.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class XmlDiffApplication {

    public static void main(String[] args) {
        SpringApplication.run(XmlDiffApplication.class, args);
    }
}
