package com.example.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

//Handles endpoints' calls /database/backup & /database/restore that need JWT token unlike /books
public class DatabaseService {

    private static DatabaseService instance;
    private final HttpClient httpClient;
    private static final String BASE_URL = "http://localhost:8088";

    private DatabaseService() {
        this.httpClient = HttpClient.newHttpClient();
    }

    public static DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }

    //calls POST /database/backup
    public String backup() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/database/backup"))
                    //endpoints protected => token
                    .header("Authorization", "Bearer " + AuthService.getInstance().getAccessToken())
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {
                return response.body(); // Ex: "Backup successful. File saved at : backup/books_backup_2026-04-27_11-00-00.json"
            }
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // calls POST /database/restore
    public String restore() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/database/restore"))
                    .header("Authorization", "Bearer " + AuthService.getInstance().getAccessToken())
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() == 200) {
                return response.body();
            }
            return null;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}