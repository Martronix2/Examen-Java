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

    @FXML
    private TextField txtRut;
    @FXML
    private TextField txtNombre;
    @FXML
    private TextField txtTelefono;
    @FXML
    private TextField txtCorreo;
    @FXML
    private TableView<Cliente> tblClientes;
    @FXML
    private TableColumn<Cliente, String> colRut;
    @FXML
    private TableColumn<Cliente, String> colNombre;
    @FXML
    private TableColumn<Cliente, String> colTelefono;
    @FXML
    private TableColumn<Cliente, String> colCorreo;

    private ClienteRepository clienteRepository;
    //Es la lista donde se muestran todos los clientes
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();

    public void inicializar(ClienteRepository repo) {
        //Crea una referencia para el repository
        this.clienteRepository = repo;

        //Configura qué dato del cliente se muestra en las columnas
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNumeroTelefono().toString()));
        colCorreo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCorreo()));

        //Vincula la observable list al table view
        tblClientes.setItems(clientes);

        //Carga los datos de un cliende seleccionado de la tabla en los espacios de texto
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                txtRut.setText(newSel.getRut());
                txtRut.setDisable(true); //Bloquea el rut
                txtNombre.setText(newSel.getNombreCompleto());
                txtTelefono.setText(newSel.getNumeroTelefono().toString());
                txtCorreo.setText(newSel.getCorreo());
            }
        });

        //Carga los clientes al iniciar
        cargarClientes();
    }

    //Obtiene la lista de todos los clientes de la BD a travez del repository
    private void cargarClientes() {
        try {
            clientes.setAll(clienteRepository.obtenerTodos());
            //Si no se llega a cargar la lista salta la exception y se muestra con un popup
        } catch (SQLException e) {
            mostrarError("Error al cargar clientes: " + e.getMessage());
        }
    }

    //Obtiene la informacion de los textField para guardarlos con el Repository y luego carga la lista
    @FXML
    private void handleGuardar() {
        try {
            Cliente c = new Cliente(txtRut.getText(), txtNombre.getText(),Integer.parseInt(txtTelefono.getText()) , txtCorreo.getText());
            clienteRepository.registrar(c);
            handleLimpiar();
            cargarClientes();
            //Si encuentra un error muestra un mensaje en popup
        }catch (NumberFormatException e){
            mostrarError("El teléfono debe ser un número entero válido de 9 digitos (sin espacios ni símbolos).");
        }catch (ValidacionException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }

    //Actualiza la informacion del cliente
    @FXML
    private void handleActualizar() {
        try {
            //Obtiene la informacion para crear un nuevo Cliente para remplazar el otro
            Cliente c = new Cliente(txtRut.getText(), txtNombre.getText(), Integer.parseInt(txtTelefono.getText()), txtCorreo.getText());
            //Actualiza los datos del cliente de la BD donde coinsida el rut con el Cliente c
            clienteRepository.actualizar(c);
            handleLimpiar();
            //Vuelve a cargar la lista con los clientes
            cargarClientes();

            //Si salta ValidacionException o SQLException muesta el error en un popup
        } catch (ValidacionException | SQLException e) {
            mostrarError(e.getMessage());
        }
    }


    //Elimina el cliente seleccionado
    @FXML
    private void handleEliminar() {
        //Obtiene el cliente seleccionado
        Cliente sel = tblClientes.getSelectionModel().getSelectedItem();

        //Si no se selecciona nada arroja un popup de error
        if (sel == null) {
            mostrarError("Selecciona un cliente para eliminar.");
            return;
        }

        //intenta eliminar el cliente donde encuentre el rut seleccionado
        try {
            clienteRepository.eliminar(sel.getRut());
            //se limpian las casillas y cargan los clientes
            handleLimpiar();
            cargarClientes();
            //Si se intenta eliminar a un cliente que tiene pedidos asociados salta la alerta
            //Primero hay que borrar todos los pedidos asociado para recien borrar al Cliente
        } catch (SQLException e) {
            mostrarError("No se puede eliminar (puede tener pedidos asociados): " + e.getMessage());
        }
    }

    //limpia y activa los espacios para colocar el texto
    @FXML
    private void handleLimpiar() {
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        tblClientes.getSelectionModel().clearSelection();
    }

    //Se crea una alerta que se puede utilizar para mostrar errores
    private void mostrarError(String mensaje) {
        //Alerta de error estandar
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}