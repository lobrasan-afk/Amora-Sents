package com.example.amorasents.controller;

import com.example.amorasents.model.Perfume;
import com.example.amorasents.model.Proveedor;
import com.example.amorasents.repository.ProveedorRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ProveedoresController {

    //objeto repository
    private final ProveedorRepository repositorio = new ProveedorRepository();

    //fxml
    @FXML
    private TextField txtRut, txtNombre, txtTelefono, txtBuscar;
    @FXML
    private Button btnCrear, btnEditar, btnEliminar, btnBuscar, btnLimpiar;
    @FXML
    private Label lblMensaje;
    @FXML
    private TableView<Proveedor> tblProveedores;
    @FXML
    private TableColumn<Proveedor, String> colRut, colNombre, colTelefono;

    // Metodo Inicializador
    @FXML
    public void initialize() {
        //columnas de la table view
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreEmpresa"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        tblProveedores.setPlaceholder(new Label("No hay proveedores registrados."));

        //pasar datos al formulario
        tblProveedores.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarEnFormulario(actual);
            }
        });

        // Asignar funcion a los botones
        btnCrear.setOnAction(event -> guardarProveedor());
        btnEditar.setOnAction(event -> modificarProveedor());
        btnEliminar.setOnAction(event -> eliminarProveedor());
        btnBuscar.setOnAction(event -> buscarProveedor());
        btnLimpiar.setOnAction(event -> {
            limpiarCampos();
            listarProveedores();
        });

        limpiarCampos();
        listarProveedores();
    }

    // metodo guardar
    public void guardarProveedor() {
        try {
            Proveedor proveedor = new Proveedor(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            repositorio.registrar(proveedor);
            listarProveedores();
            limpiarCampos();
            mostrarExito(proveedor + " registrado correctamente.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // metodo listar
    public void listarProveedores() {
        try {
            ObservableList<Proveedor> lista = FXCollections.observableArrayList(repositorio.obtenerTodos());
            tblProveedores.setItems(lista);
        } catch (Exception e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    // metodo para buscar
    public void buscarProveedor() {
        String rutBuscado = txtBuscar.getText().trim();

        if (rutBuscado.isEmpty()) {
            mostrarError("Debe ingresar el RUT a buscar.");
            return;
        }
        try {
            Proveedor proveedor = repositorio.buscar(rutBuscado);

            if (proveedor != null) {
                ObservableList<Proveedor> lista = FXCollections.observableArrayList(proveedor);
                tblProveedores.setItems(lista);
                cargarEnFormulario(proveedor);
                mostrarExito("Proveedor encontrado exitosamente.");
            } else {
                mostrarError("No se encontró un proveedor con el RUT indicado.");
            }
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // metodo modificar
    public void modificarProveedor() {
        try {
            Proveedor proveedor = new Proveedor(txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            repositorio.actualizar(proveedor);
            listarProveedores();
            limpiarCampos();
            mostrarExito(proveedor + " actualizado correctamente.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // metodo para eliminar
    public void eliminarProveedor() {
        Proveedor seleccionado = tblProveedores.getSelectionModel().getSelectedItem();
        String rut;
        if (seleccionado != null) {
            rut = seleccionado.getRut();
        } else {
            rut = txtRut.getText().trim();
        }

        if (rut.isEmpty()) {
            mostrarError("Debe seleccionar un proveedor de la tabla o indicar su RUT.");
            return;
        }
        try {
            repositorio.eliminar(rut);
            listarProveedores();
            limpiarCampos();
            mostrarExito("Proveedor " + rut + " eliminado correctamente.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }


    private void cargarEnFormulario(Proveedor proveedor) {
        txtRut.setText(proveedor.getRut());
        txtRut.setDisable(true);
        txtNombre.setText(proveedor.getNombreEmpresa());
        txtTelefono.setText(proveedor.getTelefono());
        try {
            int cantidad = repositorio.contarPerfumes(proveedor.getRut());
            if (cantidad >= Perfume.PERFUMES_PARA_DESCUENTO) {
                mostrarInfo("Editando a " + proveedor + ". Perfumes asociados: " + cantidad + ". Sus perfumes tienen 10 % de descuento");
            } else {
                mostrarInfo("Editando a " + proveedor + ". Perfumes asociados: " + cantidad);
            }
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // metodo para limpiar la ventana
    private void limpiarCampos() {
        tblProveedores.getSelectionModel().clearSelection();
        txtRut.setDisable(false);
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtBuscar.clear();
        mostrarInfo("Formulario listo para registrar un proveedor nuevo.");
    }

    // Mensajes
    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1e4620; -fx-background-color: #eef5ec; -fx-padding: 6 10;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarInfo(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #1f3a56; -fx-background-color: #eef3f8; -fx-padding: 6 10;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #8a1f1f; -fx-background-color: #fbeeee; -fx-padding: 6 10;");
        lblMensaje.setText(mensaje);
    }
}
