package com.example.diplom;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("main-app-view.fxml"));
        var scene = new Scene(fxmlLoader.load(), 1100, 720);
        var style = HelloApplication.class.getResource("styles.css");
        if (style != null) {
            scene.getStylesheets().add(style.toExternalForm());
        }
        stage.setTitle("Учет студентов колледжа");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }
}
