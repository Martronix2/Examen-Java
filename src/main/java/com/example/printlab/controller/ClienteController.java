package com.example.printlab.controller;

import com.example.printlab.Repository.ClienteRepository;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.Cliente;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClienteController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    private ClienteRepository clienteRepository;
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private boolean tablaConfigurada = false;

    // Configura la tabla al cargar el FXML e intenta cargar los clientes disponibles.
    @FXML
    public void initialize() {
        configurarTablaYSeleccion();
        cargarClientes();
    }

    private void validarRut(String rut) {
        // Entre 1 y 8 dígitos, un guion y un dígito verificador (0-9 o K)
        if (!rut.matches("^\\d{1,8}-[0-9K]$")) {
            throw new ValidacionException(
                    "El RUT debe tener hasta 8 números, un guion y su dígito verificador (ej: 12345678-K)."
            );
        }
    }
    // Inyecta el repositorio, asegura la configuración de la tabla y recarga los clientes.
    public void inicializar(ClienteRepository repo) {
        this.clienteRepository = repo;
        configurarTablaYSeleccion();
        cargarClientes();
    }

    // Garantiza que exista un repositorio disponible si se abre la vista sin inyección previa.
    private void asegurarRepositorio() {
        if (this.clienteRepository == null) {
            this.clienteRepository = new ClienteRepository(new com.example.printlab.Dao.ClienteMySQLDAO());
        }
    }

    // Configura columnas, ítems y selección de la tabla una sola vez, garantizando el repositorio.
    private void configurarTablaYSeleccion() {
        asegurarRepositorio();
        if (tablaConfigurada) {
            return;
        }

        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getNumeroTelefono())));
        colCorreo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCorreo()));

        tblClientes.setItems(clientes);

        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtRut.setText(newSel.getRut());
                txtRut.setDisable(true);
                txtNombre.setText(newSel.getNombreCompleto());
                txtTelefono.setText(String.valueOf(newSel.getNumeroTelefono()));
                txtCorreo.setText(newSel.getCorreo());
            }
        });

        tablaConfigurada = true;
    }

    // Consulta los clientes en el repositorio y actualiza la tabla.
    private void cargarClientes() {
        asegurarRepositorio();
        try {
            List<Cliente> lista = clienteRepository.obtenerTodos();
            clientes.setAll(lista);
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    // Construye un objeto Cliente validado a partir de los campos del formulario.
    private Cliente construirClienteDesdeFormulario() {
        validarRut(txtRut.getText());
        String rut = txtRut.getText() != null ? txtRut.getText().trim() : "";
        String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
        String telefonoTexto = txtTelefono.getText() != null ? txtTelefono.getText().trim() : "";
        String correo = txtCorreo.getText() != null ? txtCorreo.getText().trim() : "";

        int telefono;
        try {
            telefono = Integer.parseInt(telefonoTexto);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El teléfono debe contener solo dígitos numéricos.");
        }

        return new Cliente(rut, nombre, telefono, correo);
    }

    // Registra un nuevo cliente en la base de datos y refresca la tabla.
    @FXML
    private void handleGuardar() {
        asegurarRepositorio();
        try {
            Cliente cliente = construirClienteDesdeFormulario();
            clienteRepository.registrar(cliente);
            cargarClientes();
            handleLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente guardado", "El cliente se registró correctamente.");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudo guardar el cliente: " + e.getMessage());
        }
    }

    // Actualiza los datos del cliente seleccionado en la tabla.
    @FXML
    private void handleActualizar() {
        asegurarRepositorio();
        try {
            Cliente cliente = construirClienteDesdeFormulario();
            clienteRepository.actualizar(cliente);
            cargarClientes();
            handleLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente actualizado", "Los datos del cliente se actualizaron.");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudo actualizar el cliente: " + e.getMessage());
        }
    }

    // Elimina el cliente seleccionado tras confirmar con el usuario.
    @FXML
    private void handleEliminar() {
        asegurarRepositorio();
        Cliente seleccionado = tblClientes.getSelectionModel().getSelectedItem();
        String rut = seleccionado != null ? seleccionado.getRut() : (txtRut.getText() != null ? txtRut.getText().trim() : "");

        if (rut.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un cliente de la tabla para eliminar.");
            return;
        }

        Optional<ButtonType> confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Eliminar al cliente con RUT " + rut + "?",
                ButtonType.YES, ButtonType.NO
        ).showAndWait();

        if (confirmacion.isEmpty() || confirmacion.get() != ButtonType.YES) {
            return;
        }

        try {
            clienteRepository.eliminar(rut);
            cargarClientes();
            handleLimpiar();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Cliente eliminado", "El cliente fue eliminado.");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudo eliminar el cliente: " + e.getMessage());
        }
    }

    // Limpia los campos del formulario, habilita nuevamente el RUT y quita la selección.
    @FXML
    private void handleLimpiar() {
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        tblClientes.getSelectionModel().clearSelection();
    }

    // Muestra una alerta modal con el tipo, título y mensaje indicados.
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}