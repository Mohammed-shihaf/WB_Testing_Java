package com.testable.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.testable")
public class WhiteboxApplication {

    public static void main(String[] args) {
        SpringApplication.run(WhiteboxApplication.class, args);
    }
}
