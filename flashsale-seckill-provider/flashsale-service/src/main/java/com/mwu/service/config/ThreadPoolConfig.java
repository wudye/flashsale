package com.mwu.service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 线程池配置
 * 
 * 
 */
@Configuration
public class ThreadPoolConfig {

    /*

    基于Spring框架的线程池配置类，用于创建和管理一个线程池实例。它的主要目的是为应用程序提供一个可重用的线程池，用于异步执行任务，从而提高系统的并发处理能力。
     */
    @Bean
    public ThreadPoolExecutor taskExecutor() {
        return new ThreadPoolExecutor(2, 10, 1, TimeUnit.MINUTES,
                new LinkedBlockingDeque<>(100), new ThreadPoolExecutor.CallerRunsPolicy());
    }
}
