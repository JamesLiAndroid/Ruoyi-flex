package com.ruoyi.inspection.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 任务生成配置
 *
 * @author James (Developer Agent)
 * @date 2025-11-21
 */
@Configuration
@RequiredArgsConstructor
public class TaskGenerationConfig {

    /**
     * 任务生成线程池
     * 用于执行异步任务生成操作
     */
    @Bean(name = "taskGenerationExecutor")
    public Executor taskGenerationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);        // 核心线程数
        executor.setMaxPoolSize(5);         // 最大线程数
        executor.setQueueCapacity(50);      // 队列容量
        executor.setKeepAliveSeconds(60);   // 线程空闲时间
        executor.setThreadNamePrefix("TaskGen-");  // 线程名前缀
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
