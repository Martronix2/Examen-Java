package com.example.printlab.controller;

import com.example.printlab.Repository.ClienteRepository;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.Cliente;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.List;

public class PedidoFormController {

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtLote;
    @FXML private TextField txtProyecto;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtPeso;
    @FXML private TextField txtTiempo;

    @FXML private Label lblEsp1;
    @FXML private ComboBox<String> cmbEsp1;
    @FXML private Label lblEsp2;
    @FXML private TextField txtEsp2;

    private ClienteRepository clienteRepository;
    // TODO: Inyectar aquí el repositorio/DAO/coordinador de pedidos que usen en el proyecto (ej. PedidoRepository o PrintLabController)
    private boolean guardadoExitoso = false;

    public void inicializar(ClienteRepository clienteRepository /*, ... */) {
        this.clienteRepository = clienteRepository;
        cargarClientes();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("FDM", "SLA", "NYLON"));
        cmbTipo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> actualizarCamposEspecificos(newVal));
        cmbTipo.getSelectionModel().select("FDM");

        cmbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                return cliente == null ? "" : cliente.getNombreCompleto() + " (" + cliente.getRut() + ")";
            }

            @Override
            public Cliente fromString(String string) {
                return null;
            }
        });
    }

    private void actualizarCamposEspecificos(String tipo) {
        if ("SLA".equals(tipo)) {
            lblEsp1.setText("Resina:");
            cmbEsp1.setItems(FXCollections.observableArrayList("Estándar", "Tough", "Flexible", "Calcinable"));
            lblEsp2.setText("Capas / Post-cura:");
            txtEsp2.setPromptText("Ej: 15");
        } else if ("NYLON".equals(tipo)) {
            lblEsp1.setText("Acabado / Grado:");
            cmbEsp1.setItems(FXCollections.observableArrayList("PA12", "PA11", "Glass-Filled"));
            lblEsp2.setText("Temperatura (°C):");
            txtEsp2.setPromptText("Ej: 180");
        } else {
            lblEsp1.setText("Material:");
            cmbEsp1.setItems(FXCollections.observableArrayList("PLA", "ABS", "PETG"));
            lblEsp2.setText("Relleno (10-100%):");
            txtEsp2.setPromptText("Ej: 20");
        }
        if (!cmbEsp1.getItems().isEmpty()) {
            cmbEsp1.getSelectionModel().selectFirst();
        }
    }

    private void cargarClientes() {
        if (clienteRepository == null) {
            return;
        }
        try {
            List<Cliente> clientes = clienteRepository.obtenerTodos();
            cmbCliente.setItems(FXCollections.observableArrayList(clientes));
            if (!clientes.isEmpty()) {
                cmbCliente.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            String tipo = cmbTipo.getValue();
            String lote = txtLote.getText() != null ? txtLote.getText().trim() : "";
            String proyecto = txtProyecto.getText() != null ? txtProyecto.getText().trim() : "";
            Cliente cliente = cmbCliente.getValue();
            String variante = cmbEsp1.getValue();

            if (tipo == null || lote.isEmpty() || proyecto.isEmpty() || cliente == null || variante == null) {
                throw new ValidacionException("Completa todos los campos obligatorios del pedido.");
            }

            double peso = Double.parseDouble(txtPeso.getText().trim().replace(',', '.'));
            double tiempo = Double.parseDouble(txtTiempo.getText().trim().replace(',', '.'));
            double extra = Double.parseDouble(txtEsp2.getText().trim().replace(',', '.'));

            if (peso < 1 || peso > 5000) {
                throw new ValidacionException("El peso debe estar entre 1 y 5000 g.");
            }
            if (tiempo < 0.1 || tiempo > 72) {
                throw new ValidacionException("El tiempo debe estar entre 0.1 y 72 h.");
            }
            if ("FDM".equals(tipo) && (extra < 10 || extra > 100)) {
                throw new ValidacionException("El relleno en FDM debe estar entre 10% y 100%.");
            }

            // Construir el objeto de pedido correspondiente (FDM / SLA / NYLON) y guardarlo vía repositorio/DAO/PrintLabController

            guardadoExitoso = true;
            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Formato numérico", "Revisa peso, tiempo y parámetro numérico.");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtLote.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}