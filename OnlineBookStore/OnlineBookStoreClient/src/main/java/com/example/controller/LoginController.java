package com.example.controller;

import com.example.MainApp;
import com.example.service.AuthService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class LoginController {

    //FXML connects this var to the component fx:id="emailField"

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    //called when user clicks on "Login"
    @FXML
    private void handleLogin() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }

        //lets AuthService handle auth
        boolean success = AuthService.getInstance().login(email, password);

        if (success) {
            // Login success ==> change of screen
            try {
                MainApp.showBooksScreen();
            } catch (Exception e) {
                errorLabel.setText("Error loading main screen.");
                e.printStackTrace();
            }
        } else {
            // Login fail : error message
            errorLabel.setText("Invalid email or password.");
            passwordField.clear();
        }
    }

    @FXML
    private void handleSignUp() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please fill in all fields.");
            return;
        }

        try {
            //build http request for /auth/signUp
            String requestBody = String.format(
                    "{\"email\": \"%s\", \"password\": \"%s\"}",
                    email, password
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://localhost:8087/auth/signUp"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                //signing up success
                errorLabel.setStyle("-fx-text-fill: green;");
                errorLabel.setText("Account created! You can now login.");
            } else {
                errorLabel.setStyle("-fx-text-fill: red;");
                errorLabel.setText("Sign up failed. Email may already exist.");
            }

        } catch (Exception e) {
            errorLabel.setStyle("-fx-text-fill: red;");
            errorLabel.setText("Network error.");
            e.printStackTrace();
        }
    }
}