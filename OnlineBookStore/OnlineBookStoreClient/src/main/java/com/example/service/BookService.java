package com.example.service;

import com.example.model.Book;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;

public class BookService {

    private static BookService instance;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private static final String BASE_URL = "http://localhost:8088";

    private BookService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        //save of JavaTimeModule to handles LocalDate
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public static BookService getInstance() {
        if (instance == null) {
            instance = new BookService();
        }
        return instance;
    }

    //method to build the header Authorization
    private String getBearerToken() {
        return "Bearer " + AuthService.getInstance().getAccessToken();
    }

    public List<Book> getAllBooks() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/books"))
                    .header("Authorization", getBearerToken())
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {

                Book[] books = objectMapper.readValue(response.body(), Book[].class);
                return Arrays.asList(books);
            }
            return List.of();

        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public Book createBook(Book book) {
        try {
            String requestBody = objectMapper.writeValueAsString(book);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/books"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", getBearerToken())
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {
                // Le backend retourne le livre créé avec son ID (on le parse et on le retourne)
                return objectMapper.readValue(response.body(), Book.class);
            }
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public Book updateBook(Long id, Book book) {
        try {
            String requestBody = objectMapper.writeValueAsString(book);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/books/" + id))
                    .header("Content-Type", "application/json")
                    .header("Authorization", getBearerToken())
                    .PUT(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {
                return objectMapper.readValue(response.body(), Book.class);
            }
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean deleteBook(Long id) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/books/" + id))
                    .header("Authorization", getBearerToken())
                    .DELETE()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            return response.statusCode() == 204;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}