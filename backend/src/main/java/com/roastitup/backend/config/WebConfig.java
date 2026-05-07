package com.roastitup.backend.config; // Adjust this if your package structure is different

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Apply to all your API endpoints
                .allowedOrigins("http://127.0.0.1:5173", "http://localhost:5173") // Allow your React app
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // OPTIONS is crucial for preflight
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}