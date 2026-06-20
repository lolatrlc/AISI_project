package com.example.config;

public class AppConfig {

    public static final String ENTITY_NAME = "book";

    public static final String BASE_URL = "http://localhost:8088/books";

    public static final String TIMESTAMP_FORMAT = "yyyy-MM-dd_HH-mm-ss";

    public static final String JWT_TOKEN = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ0ZXN0QG1haWwuY29tIiwiaWF0IjoxNzgxNzc1MzkwLCJleHAiOjE3ODIzODAxOTB9.ljqYfheP1H5B8lXWas1IiYIbO3RNvREBRaJ5U6hKUjw";

    // queues names
    public static final String QUEUE_GET_ALL = "books.get-all";
    public static final String QUEUE_GET_ONE = "books.get-one";
    public static final String QUEUE_CREATE  = "books.create";
    public static final String QUEUE_UPDATE  = "books.update";
    public static final String QUEUE_DELETE  = "books.delete";

    private AppConfig() {}
}