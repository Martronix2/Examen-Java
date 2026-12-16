package com.example.printlab.controller;

import com.example.printlab.Repository.ClienteRepository;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.Cliente;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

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

    public void inicializar(ClienteRepository repo) {
        this.clienteRepository = repo;
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroTelefono().toString()));
        colCorreo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCorreo()));

        tblClientes.setItems(clientes);
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtRut.setText(newSel.getRut());
                txtRut.setDisable(true);
                txtNombre.setText(newSel.getNombreCompleto());
                txtTelefono.setText(newSel.getNumeroTelefono().toString());
                txtCorreo.setText(newSel.getCorreo());
            }
        });
        cargarClientes();
    }

    private void cargarClientes() {
        try {
            clientes.setAll(clienteRepository.obtenerTodos());
        } catch (SQLException e) {
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            Cliente c = new Cliente(txtRut.getText(), txtNombre.getText(),Integer.parseInt(txtTelefono.getText()) , txtCorreo.getText());
            clienteRepository.registrar(c);
            handleLimpiar();
            cargarClientes();
        } catch (ValidacionException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void handleActualizar() {
        try {
            Cliente c = new Cliente(txtRut.getText(), txtNombre.getText(), Integer.parseInt(txtTelefono.getText()), txtCorreo.getText());
            clienteRepository.actualizar(c);
            handleLimpiar();
            cargarClientes();
        } catch (ValidacionException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void handleEliminar() {
        Cliente sel = tblClientes.getSelectionModel().getSelectedItem();
        if (sel == null) {
            mostrarError("Selecciona un cliente para eliminar.");
            return;
        }
        try {
            clienteRepository.eliminar(sel.getRut());
            handleLimpiar();
            cargarClientes();
        } catch (SQLException e) {
            mostrarError("No se puede eliminar (puede tener pedidos asociados): " + e.getMessage());
        }
    }

    @FXML
    private void handleLimpiar() {
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        tblClientes.getSelectionModel().clearSelection();
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}