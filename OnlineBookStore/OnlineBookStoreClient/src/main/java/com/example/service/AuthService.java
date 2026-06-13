package com.example.service;

import com.example.model.AuthResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

//AuthService = singleton = only 1 instance ==> allow every service to get the token without passing it as a parameter
public class AuthService {

    private static AuthService instance;

    private final HttpClient httpClient;

    private final ObjectMapper objectMapper;

    // token stored in memory after login ==> volatile to have the more recent value
    private volatile String accessToken;
    private volatile String refreshToken;

    private static final String BASE_URL = "http://localhost:8088";

    private AuthService() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    //try to connect with email + pwd ==> if ok, true & stores token
    public boolean login(String email, String password) {
        try {
            //built of the JSON
            String requestBody = String.format(
                    "{\"email\": \"%s\", \"password\": \"%s\"}",
                    email, password
            );

            //built of the HTTP request
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/auth/login"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            //sent of the request and got response
            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            //if success from the back, parse of the JSON and storage of tokens
            if (response.statusCode() == 200) {
                AuthResponse authResponse = objectMapper.readValue(
                        response.body(),
                        AuthResponse.class
                );
                this.accessToken = authResponse.getAccessToken();
                this.refreshToken = authResponse.getRefreshToken();
                return true;
            }

            //else : login fails
            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    //getter of the token used by book&databaseService to build the header
    public String getAccessToken() {
        return accessToken;
    }

    //deletes tokens
    public void logout() {
        this.accessToken = null;
        this.refreshToken = null;
    }

    //says if user is connected (if the token is in memory)
    public boolean isLoggedIn() {
        return accessToken != null;
    }
}