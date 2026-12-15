package com.example.printlab.controller;

import com.example.printlab.model.MaterialImpresion;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class MainController {

    //IMPLEMENTAR LUEGO
    @FXML
    private TextField txtBuscar;

    //Tabla con sus columnas
    @FXML private TableView<MaterialImpresion> tblPedidos;
    @FXML private TableColumn<MaterialImpresion, String> colLote;
    @FXML private TableColumn<MaterialImpresion, String> colTipo;
    @FXML private TableColumn<MaterialImpresion, String> colProyecto;
    @FXML private TableColumn<MaterialImpresion, String> colCliente;
    @FXML private TableColumn<MaterialImpresion, Number> colPeso;
    @FXML private TableColumn<MaterialImpresion, Number> colTiempo;
    @FXML private TableColumn<MaterialImpresion, String> colDetalle;
    @FXML private TableColumn<MaterialImpresion, String> colEstado;
    @FXML private TableColumn<MaterialImpresion, String> colCosto;



    @FXML private Label lblResumen;
}
