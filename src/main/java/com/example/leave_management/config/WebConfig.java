package com.example.leave_management.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminAuthenticationInterceptor adminAuthenticationInterceptor;
    private final EmployeeAuthInterceptor employeeAuthInterceptor;

    public WebConfig(
            AdminAuthenticationInterceptor adminAuthenticationInterceptor,
            EmployeeAuthInterceptor employeeAuthInterceptor) {
        this.adminAuthenticationInterceptor = adminAuthenticationInterceptor;
        this.employeeAuthInterceptor = employeeAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        // Admin protection
        registry.addInterceptor(adminAuthenticationInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/login");

        // Employee protection
        registry.addInterceptor(employeeAuthInterceptor)
                .addPathPatterns(
                        "/dashboard",
                        "/leave/**",
                        "/profile"
                );
    }
}