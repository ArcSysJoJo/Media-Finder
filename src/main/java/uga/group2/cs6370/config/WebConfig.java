/**
 * Code derived from starter code provided for a CSCI 6370 project developed by Dr. Sami Menik
 * 
 * Copyright (c) 2026 Sami Menik, PhD. All rights reserved.
 */

package uga.group2.cs6370.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import uga.group2.cs6370.components.AuthInterceptor;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Autowired
    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    /**
     * This is where we register the interceptor to the URL patterns
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                // Only protect backend API endpoints; let SpaConfig serve React routes freely
                .addPathPatterns("/api/**")
                // Exclude public authentication endpoints
                .excludePathPatterns("/api/login", "/api/register");
    }
}
