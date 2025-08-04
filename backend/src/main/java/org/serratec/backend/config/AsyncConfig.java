package org.serratec.backend.config;

import java.util.concurrent.Executor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync 
public class AsyncConfig {

    public static final String SSE_EXECUTOR = "sseTaskExecutor";

    @Bean(name = SSE_EXECUTOR)
    public Executor sseTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);   
        executor.setMaxPoolSize(10);   
        executor.setQueueCapacity(25);
        executor.setThreadNamePrefix("SseThread-");
        executor.initialize();
        return executor;
    }
}