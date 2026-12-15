package com.example.printlab.controller;

import com.example.printlab.Dao.ClienteMySQLDAO;
import com.example.printlab.Repository.ClienteRepository;
import com.example.printlab.model.Cliente;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class ClienteController {
    @FXML
    private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;

    private final ClienteRepository clienteRepository = new ClienteRepository(new ClienteMySQLDAO());



}
