package com.example.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    public static final String ENTITY_NAME = "book";

    public static final String BASE_URL = "http://localhost:8088/books";

    public static final String OUTPUT_DIR = "camel-logs";

    public static final String TIMESTAMP_FORMAT = "yyyy-MM-dd_HH-mm-ss";

    public static final String JWT_TOKEN = "Bearer ";
}