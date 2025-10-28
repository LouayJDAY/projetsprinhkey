package com.louay.animaux.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class WebConfig {
    // CORS configuration is now handled in SecurityConfig.java to avoid duplicate headers
    // The previous CORS configuration was causing duplicate Access-Control-Allow-Origin headers
} 