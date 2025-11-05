package com.mwu.common;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class CommenServiceApplication {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(CommenServiceApplication.class, args);
    }
}
