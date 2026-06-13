package com.example.model;

//used to receive the backend response after the login - DTO
public class AuthResponse {

    private String accessToken;
    private String refreshToken;

    public AuthResponse() {}

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }
}