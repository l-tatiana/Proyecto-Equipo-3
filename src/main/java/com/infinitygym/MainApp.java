package com.infinitygym;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Punto de entrada principal JavaFX 25 para Infinity Gym (Patrón MVC).
 */
public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("Infinity Gym - Sistema de Gestión");
        var iconStream = MainApp.class.getResourceAsStream("/images/infinity_gym_icon.png");
        if (iconStream != null) {
            primaryStage.getIcons().add(new Image(iconStream));
        }
        primaryStage.setMinWidth(1040);
        primaryStage.setMinHeight(680);
        mostrarLogin();
        primaryStage.show();
    }

    public static void mostrarLogin() throws IOException {
        cargarEscena("/fxml/LoginView.fxml", 1080, 700, "Infinity Gym — Iniciar Sesión");
    }

    public static void mostrarLayoutPrincipal() throws IOException {
        cargarEscena("/fxml/MainLayout.fxml", 1320, 820, "Infinity Gym — Dashboard Administrativo");
    }

    private static void cargarEscena(String fxmlPath, double width, double height, String title) throws IOException {
        Parent root = FXMLLoader.load(Objects.requireNonNull(MainApp.class.getResource(fxmlPath),
                "No se encontró la vista FXML: " + fxmlPath));
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(Objects.requireNonNull(
                MainApp.class.getResource("/css/material-dark.css")).toExternalForm());
        primaryStage.setTitle(title);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
