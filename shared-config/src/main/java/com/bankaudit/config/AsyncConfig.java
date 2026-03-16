package com.bankaudit.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
@EnableScheduling
public class AsyncConfig {

    @Autowired
    private Environment environment;

    @Bean
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(environment.getProperty("async.core-pool-size", Integer.class, 10));
        executor.setMaxPoolSize(environment.getProperty("async.max-pool-size", Integer.class, 20));
        executor.setQueueCapacity(500);
        executor.setThreadNamePrefix("baas-async-");
        executor.initialize();
        return executor;
    }
}
