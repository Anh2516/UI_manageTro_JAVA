package com.example.quanlytro;

import com.example.quanlytro.service.RoomDataService;
import com.example.quanlytro.ui.RoomManagerStage;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        RoomDataService.getInstance().ensureLoaded();
        new RoomManagerStage(primaryStage).show();
    }

    @Override
    public void stop() {
        RoomDataService.getInstance().save();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
