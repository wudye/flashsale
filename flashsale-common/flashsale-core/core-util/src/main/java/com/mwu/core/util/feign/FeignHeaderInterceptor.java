package com.mwu.core.util.feign;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Enumeration;

/**
 * feign header传递拦截器
 */
@Configuration
public class FeignHeaderInterceptor implements RequestInterceptor {
    @Override
    public void apply(RequestTemplate template) {
        ServletRequestAttributes attributes = (ServletRequestAttributes)
                RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            System.out.println("FeignHeaderInterceptor.apply" + request);
            Enumeration<String> headerNames = request.getHeaderNames();
            System.out.println("FeignHeaderInterceptor.apply" + headerNames);
            if (headerNames != null) {
                while (headerNames.hasMoreElements()) {
                    String name = headerNames.nextElement();
                    String values = request.getHeader(name);
                    template.header(name, values);
                    System.out.println("FeignHeaderInterceptor.apply name=" + name + ", values=" + values);
                }
            }
        }
    }
}
