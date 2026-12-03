package com.example.leave_management.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ManagerWebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ManagerAuthInterceptor())
                .addPathPatterns("/manager/**")
                .excludePathPatterns(
                        "/manager/login",
                        "/manager/register",
                        "/manager/logout",
                        "/manager/access-denied"
                );
    }
}
