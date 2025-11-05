package com.mwu.core.util.entity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;



@Component("securityAuditorAware")
public class SecurityAuditorAware implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            // 返回默认值以避免数据库非空约束失败
            return Optional.of("system");
        }
        return Optional.ofNullable(auth.getName());
    }
}
/*
 从 SecurityContext 获取用户名；加 DEBUG 日志方便排查，找不到则回退为 "system"

public class SecurityAuditorAware implements AuditorAware<String> {
    private static final Logger log = LoggerFactory.getLogger(SecurityAuditorAware.class);

    @Override
    public Optional<String> getCurrentAuditor() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && auth.getName() != null) {
                String name = auth.getName();
                log.debug("Auditor found: {}", name);
                return Optional.of(name);
            }
        } catch (Exception ex) {
            log.warn("Failed to get auditor from SecurityContext", ex);
        }
        log.debug("Auditor fallback to system");
        return Optional.of("system");
    }
}
*/