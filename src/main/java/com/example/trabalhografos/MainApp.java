package com.example.trabalhografos;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlLocation = getClass().getResource("main-view.fxml");
        FXMLLoader fxmlLoader = new FXMLLoader(fxmlLocation);
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);

        // --- AQUI ESTÁ A MUDANÇA ---
        // Carregamos nosso arquivo CSS local
        String css = this.getClass().getResource("dark-theme.css").toExternalForm();
        scene.getStylesheets().add(css);

        stage.setTitle("Trabalho Prático 2 - Algoritmos em Grafos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}