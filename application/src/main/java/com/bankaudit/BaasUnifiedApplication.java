package com.bankaudit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.bankaudit")
@EnableConfigurationProperties
@EnableAsync
@EnableScheduling
public class BaasUnifiedApplication {
    public static void main(String[] args) {
        SpringApplication.run(BaasUnifiedApplication.class, args);
    }
}
