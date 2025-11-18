package com.multitenant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.multitenant")
public class SaasPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(SaasPlatformApplication.class, args);
    }
}
