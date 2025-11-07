package com.mwu.core.util.entity;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.domain.AuditorAware;

/*
 启用 JPA 审计并把 AuditorAware 注册为 Spring Bean（确保此类包在组件扫描范围内）
*/
//@Configuration
//@EnableJpaAuditing
public class JpaAuditingConfig {

//    @Bean
//    public AuditorAware<String> auditorAware() {
//        return new SecurityAuditorAware();
//    }
}
