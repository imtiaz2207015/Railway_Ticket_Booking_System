package com.railway.railwaymanagementsystem;

import javafx.application.Application;
import javafx.stage.Stage;
import util.SceneSwitcher;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        SceneSwitcher.setPrimaryStage(primaryStage);

        SceneSwitcher.switchScene(
                "login.fxml",
                "Railway Management System - Login"
        );

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

