package com.example;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

//javaFX calls start() directly
public class MainApp extends Application {

    //stage = main window ==> static to change screen from any controller
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        showLoginScreen();

        primaryStage.setTitle("Online Book Store");
        primaryStage.show();
    }

    //load and show the login screen
    public static void showLoginScreen() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/example/login.fxml")
        );
        Scene scene = new Scene(loader.load(), 400, 300);
        primaryStage.setScene(scene);
    }

    //load and show the main screen
    public static void showBooksScreen() throws Exception {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("/com/example/book.fxml")
        );
        Scene scene = new Scene(loader.load(), 900, 600);
        primaryStage.setScene(scene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}