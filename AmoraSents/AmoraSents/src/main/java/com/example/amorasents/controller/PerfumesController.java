package com.example.amorasents.controller;

import com.example.amorasents.model.Perfume;
import com.example.amorasents.model.PerfumeDupe;
import com.example.amorasents.model.PerfumeOriginal;
import com.example.amorasents.model.Proveedor;
import com.example.amorasents.repository.PerfumeRepository;
import com.example.amorasents.repository.ProveedorRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Locale;

/**
 * PASO 8 - CONTROLADOR de la pantalla Perfumes.
 * Solo maneja la pantalla: lee el formulario, llama al Repository y muestra el resultado.
 * Los errores de datos vienen del modelo (IllegalArgumentException) y se muestran en el mensaje de abajo.
 */
public class PerfumesController {

    // CREAR LOS OBJETOS DEL REPOSITORY
    private final PerfumeRepository repositorio = new PerfumeRepository();
    private final ProveedorRepository proveedorRepositorio = new ProveedorRepository();

    //fxml
    @FXML
    private ComboBox<String> cmbTipo, cmbFamilia;
    @FXML
    private ComboBox<Proveedor> cmbProveedor;
    @FXML
    private TextField txtCodigo, txtNombre, txtMarca, txtPrecioCompra, txtPais, txtCasa,
            txtMarcaInspiracion, txtFragancia, txtBuscar;
    @FXML
    private Spinner<Integer> spnMl, spnStock;
    @FXML
    private Button btnCrear, btnEditar, btnDescontinuar, btnEliminar, btnBuscar, btnLimpiar;
    @FXML
    private Label lblMensaje;
    @FXML
    private TableView<Perfume> tblPerfumes;
    @FXML
    private TableColumn<Perfume, Integer> colMl, colStock;
    @FXML
    private TableColumn<Perfume, String> colCodigo, colTipo, colNombre, colMarca, colCompra,
            colDescuento, colVenta, colGanancia, colEstado, colProveedor;

    // Metodo Inicializador
    @FXML
    public void initialize() {

        // Cargar comboBox
        cmbTipo.getItems().addAll(PerfumeOriginal.TIPO, PerfumeDupe.TIPO);
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> habilitarSegunTipo());
        cmbFamilia.getItems().addAll(PerfumeDupe.FAMILIAS);

        // Configurar Spinners
        spnMl.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 100));
        spnStock.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 100000, 1));

        // Configurar las columnas de la table view (atributos del objeto)
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colMl.setCellValueFactory(new PropertyValueFactory<>("mililitros"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colProveedor.setCellValueFactory(new PropertyValueFactory<>("rutProveedor"));
        colDescuento.setCellValueFactory(new PropertyValueFactory<>("descuentoTexto"));
        // Columnas calculadas (C2 y R4): se muestran con formato $xx.xxx
        colCompra.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", c.getValue().getPrecioCompra())));
        colVenta.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", c.getValue().getPrecioVenta())));
        colGanancia.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.forLanguageTag("es-CL"), "$%,.0f", c.getValue().getGananciaEstimada())));
        tblPerfumes.setPlaceholder(new Label("No hay perfumes registrados."));

        // Al seleccionar una fila, sus datos pasan al formulario
        tblPerfumes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            if (actual != null) {
                cargarEnFormulario(actual);
            }
        });

        // Asignar funcion a los botones
        btnCrear.setOnAction(event -> guardarPerfume());
        btnEditar.setOnAction(event -> modificarPerfume());
        btnDescontinuar.setOnAction(event -> descontinuarPerfume());
        btnEliminar.setOnAction(event -> eliminarPerfume());
        btnBuscar.setOnAction(event -> buscarPerfume());
        btnLimpiar.setOnAction(event -> {
            limpiarCampos();
            listarPerfumes();
        });

        cargarProveedores();
        limpiarCampos();
        listarPerfumes();
    }

    // metodo guardar perfume
    public void guardarPerfume() {
        try {
            Perfume perfume = crearDesdeFormulario();   // aquí el modelo valida los datos
            repositorio.registrar(perfume);             // aquí el Repository valida las reglas de negocio
            listarPerfumes();
            limpiarCampos();
            mostrarExito(perfume + " registrado correctamente (Disponible).");
        } catch (NumberFormatException e) {
            mostrarError("Precio de compra: ingrese un número, por ejemplo 35000.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // metodo listar perfumes
    public void listarPerfumes() {
        try {
            ObservableList<Perfume> lista = FXCollections.observableArrayList(repositorio.obtenerTodos());
            tblPerfumes.setItems(lista);
        } catch (Exception e) {
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    // metodo para buscar por su código
    public void buscarPerfume() {
        String codigoBuscado = txtBuscar.getText().trim();

        if (codigoBuscado.isEmpty()) {
            mostrarError("Debe ingresar el código a buscar.");
            return;
        }
        try {
            Perfume perfume = repositorio.buscar(codigoBuscado);

            if (perfume != null) {
                // mostrar solo a ese perfume en la tabla y llenar el formulario
                ObservableList<Perfume> lista = FXCollections.observableArrayList(perfume);
                tblPerfumes.setItems(lista);
                cargarEnFormulario(perfume);
                mostrarExito("Perfume encontrado exitosamente.");
            } else {
                mostrarError("No se encontró un perfume con el código indicado.");
            }
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // metodo modificar perfume
    public void modificarPerfume() {
        try {
            Perfume perfume = crearDesdeFormulario();
            perfume.actualizarStock(perfume.getStock());
            repositorio.actualizar(perfume);
            listarPerfumes();
            limpiarCampos();
            mostrarExito(perfume + " actualizado correctamente (" + perfume.getEstado() + ").");
        } catch (NumberFormatException e) {
            mostrarError("ingrese un precio de compra, por ejemplo 35000.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // metodo para descontinuar
    public void descontinuarPerfume() {
        String codigo = obtenerCodigoElegido();

        if (codigo.isEmpty()) {
            mostrarError("Debe seleccionar un perfume de la tabla.");
            return;
        }
        try {
            repositorio.descontinuar(codigo);
            listarPerfumes();
            limpiarCampos();
            mostrarExito("Perfume " + codigo + " descontinuado: ya no puede volver a comercializarse.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    // metodo para eliminar
    public void eliminarPerfume() {
        String codigo = obtenerCodigoElegido();

        if (codigo.isEmpty()) {
            mostrarError("Debe seleccionar un perfume de la tabla o indicar su código.");
            return;
        }
        try {
            repositorio.eliminar(codigo);
            listarPerfumes();
            limpiarCampos();
            mostrarExito("Perfume " + codigo + " eliminado correctamente.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }


    // capturar el perfume desde la tabla
    private String obtenerCodigoElegido() {
        Perfume seleccionado = tblPerfumes.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            return seleccionado.getCodigo();
        }
        return txtCodigo.getText().trim();
    }

    private void cargarProveedores() {
        try {
            cmbProveedor.getItems().addAll(proveedorRepositorio.obtenerTodos());
        } catch (Exception e) {
            mostrarError("Error: " + e.getMessage());
        }
    }

    //crea perfume
    private Perfume crearDesdeFormulario() {
        if (cmbTipo.getValue() == null) {
            throw new IllegalArgumentException("Tipo: seleccione Original o Dupe.");
        }
        if (cmbProveedor.getValue() == null) {
            throw new IllegalArgumentException("Proveedor: seleccione un proveedor.");
        }
        double precio = Double.parseDouble(txtPrecioCompra.getText().trim());
        String rut = cmbProveedor.getValue().getRut();

        if (PerfumeOriginal.TIPO.equals(cmbTipo.getValue())) {
            return new PerfumeOriginal(txtCodigo.getText(), txtNombre.getText(), txtMarca.getText(),
                    spnMl.getValue(), precio, spnStock.getValue(), rut, txtPais.getText(), txtCasa.getText());
        }
        return new PerfumeDupe(txtCodigo.getText(), txtNombre.getText(), txtMarca.getText(),
                spnMl.getValue(), precio, spnStock.getValue(), rut,
                txtMarcaInspiracion.getText(), txtFragancia.getText(), cmbFamilia.getValue());
    }

    private void cargarEnFormulario(Perfume perfume) {
        cmbTipo.setValue(perfume.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(perfume.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(perfume.getNombre());
        txtMarca.setText(perfume.getMarca());
        spnMl.getValueFactory().setValue(perfume.getMililitros());
        txtPrecioCompra.setText(String.valueOf(perfume.getPrecioCompra()));
        spnStock.getValueFactory().setValue(perfume.getStock());
        for (Proveedor proveedor : cmbProveedor.getItems()) {
            if (proveedor.getRut().equals(perfume.getRutProveedor())) {
                cmbProveedor.setValue(proveedor);
            }
        }
        if (perfume instanceof PerfumeOriginal original) {
            txtPais.setText(original.getPaisOrigen());
            txtCasa.setText(original.getCasaPerfumista());
        } else if (perfume instanceof PerfumeDupe dupe) {
            txtMarcaInspiracion.setText(dupe.getMarcaInspiracion());
            txtFragancia.setText(dupe.getFraganciaInspiracion());
            cmbFamilia.setValue(dupe.getFamiliaOlfativa());
        }
        mostrarInfo("Editando a " + perfume + " [" + perfume.getEstado() + "].");
    }

    //para habilitar
    private void habilitarSegunTipo() {
        boolean original = PerfumeOriginal.TIPO.equals(cmbTipo.getValue());
        boolean dupe = PerfumeDupe.TIPO.equals(cmbTipo.getValue());
        txtPais.setDisable(!original);
        txtCasa.setDisable(!original);
        txtMarcaInspiracion.setDisable(!dupe);
        txtFragancia.setDisable(!dupe);
        cmbFamilia.setDisable(!dupe);
    }

    // metodo para limpiar la ventana
    private void limpiarCampos() {
        tblPerfumes.getSelectionModel().clearSelection();
        cmbTipo.setDisable(false);
        txtCodigo.setDisable(false);
        cmbTipo.setValue(null);
        txtCodigo.clear();
        txtNombre.clear();
        txtMarca.clear();
        txtBuscar.clear();
        spnMl.getValueFactory().setValue(100);
        txtPrecioCompra.clear();
        spnStock.getValueFactory().setValue(1);
        cmbProveedor.setValue(null);
        txtPais.clear();
        txtCasa.clear();
        txtMarcaInspiracion.clear();
        txtFragancia.clear();
        cmbFamilia.setValue(null);
        habilitarSegunTipo();
        mostrarInfo("Formulario listo para registrar un perfume nuevo.");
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
