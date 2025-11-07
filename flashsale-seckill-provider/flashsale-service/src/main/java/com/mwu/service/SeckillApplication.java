package com.mwu.service;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableDiscoveryClient
@EntityScan(basePackages = "com.mwu.service.entity")
@EnableJpaRepositories(basePackages = "com.mwu.service.repository")
@EnableFeignClients(basePackages = "com.mwu.order.api")

public class SeckillApplication {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(SeckillApplication.class, args);
    }
}
