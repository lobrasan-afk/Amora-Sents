package com.example.amorasents.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

import java.io.IOException;

/** PASO 8 - CONTROLADOR de la ventana de inicio: el menú abre cada pantalla en otra ventana (navegación entre vistas). */
public class MainController {

    @FXML
    private MenuItem itemAdministrarPerfumes;

    @FXML
    private MenuItem itemAdministrarProveedores;

    @FXML
    private MenuItem itemCerrarSesion;

    @FXML
    public void initialize() {
        // Asociar las opciones del menú con sus métodos
        itemAdministrarPerfumes.setOnAction(event ->
                abrirVentana("/com/example/amorasents/view/perfumes-view.fxml", "Amora Sents — Perfumes"));
        itemAdministrarProveedores.setOnAction(event ->
                abrirVentana("/com/example/amorasents/view/proveedores-view.fxml", "Amora Sents — Proveedores"));
        itemCerrarSesion.setOnAction(event -> Platform.exit());
    }

    private void abrirVentana(String vista, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(vista));
            Parent root = loader.load();

            Stage ventana = new Stage();
            ventana.setTitle(titulo);
            ventana.setScene(new Scene(root));
            ventana.show();
        } catch (IOException e) {
            e.getMessage();
        }
    }
}
