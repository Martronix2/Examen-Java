package com.example.printlab.controller;

import com.example.printlab.Dao.ClienteMySQLDAO;
import com.example.printlab.Repository.ClienteRepository;
import com.example.printlab.exception.ValidacionException;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;

    @FXML private TableView<PedidoRow> tblPedidos;
    @FXML private TableColumn<PedidoRow, String> colLote;
    @FXML private TableColumn<PedidoRow, String> colTipo;
    @FXML private TableColumn<PedidoRow, String> colProyecto;
    @FXML private TableColumn<PedidoRow, String> colCliente;
    @FXML private TableColumn<PedidoRow, Double> colPeso;
    @FXML private TableColumn<PedidoRow, Double> colTiempo;
    @FXML private TableColumn<PedidoRow, String> colDetalle;
    @FXML private TableColumn<PedidoRow, String> colEstado;
    @FXML private TableColumn<PedidoRow, Double> colCosto;

    @FXML private Label lblResumen;

    private ClienteRepository clienteRepository;
    private PrintLabController printLabController;

    private final ObservableList<PedidoRow> pedidosBase = FXCollections.observableArrayList();
    private final FilteredList<PedidoRow> pedidosFiltrados = new FilteredList<>(pedidosBase, p -> true);

    // Recibe las dependencias principales y dispara la carga inicial de pedidos.
    public void inicializar(ClienteRepository clienteRepository, PrintLabController printLabController) {
        this.clienteRepository = clienteRepository != null
                ? clienteRepository
                : new ClienteRepository(new ClienteMySQLDAO());
        this.printLabController = printLabController != null
                ? printLabController
                : new PrintLabController(this.clienteRepository);
        cargarPedidos();
    }

    @FXML
    // Configura las columnas, vincula la lista filtrada a la tabla, activa el buscador y actualiza el contador.
    public void initialize() {
        configurarColumnas();
        tblPedidos.setItems(pedidosFiltrados);
        configurarBusqueda();
        actualizarResumen();
    }

    // Asocia cada columna de la tabla con su dato correspondiente de PedidoRow.
    private void configurarColumnas() {
        colLote.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().codigoLote()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().tipoImpresion()));
        colProyecto.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().nombreProyecto()));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().nombreCliente()));
        colPeso.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().peso()).asObject());
        colTiempo.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().tiempoHoras()).asObject());
        colDetalle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().detalleTecnico()));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().estado()));
        colCosto.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().costoTotal()).asObject());
    }

    // Filtra la tabla en tiempo real según el texto ingresado en txtBuscar y refresca el resumen.
    private void configurarBusqueda() {
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = newVal == null ? "" : newVal.trim().toLowerCase();
            pedidosFiltrados.setPredicate(pedido -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return contiene(pedido.codigoLote(), filtro)
                        || contiene(pedido.nombreProyecto(), filtro)
                        || contiene(pedido.nombreCliente(), filtro)
                        || contiene(pedido.tipoImpresion(), filtro)
                        || contiene(pedido.estado(), filtro)
                        || contiene(pedido.detalleTecnico(), filtro);
            });
            actualizarResumen();
        });
    }

    // Comprueba si un texto contiene el filtro buscado sin distinguir mayúsculas ni fallar por nulos.
    private boolean contiene(String valor, String filtro) {
        return valor != null && valor.toLowerCase().contains(filtro);
    }

    // Consulta las impresiones desde PrintLabController, llena la lista base y actualiza el resumen.
    private void cargarPedidos() {
        pedidosBase.clear();
        if (printLabController != null) {
            try {
                List<Object[]> filas = printLabController.listarImpresionesParaTabla();
                for (Object[] fila : filas) {
                    if (fila.length >= 9) {
                        pedidosBase.add(new PedidoRow(
                                String.valueOf(fila[0]),
                                String.valueOf(fila[1]),
                                String.valueOf(fila[2]),
                                String.valueOf(fila[3]),
                                fila[4] instanceof Number n4 ? n4.doubleValue() : 0.0,
                                fila[5] instanceof Number n5 ? n5.doubleValue() : 0.0,
                                fila[6] instanceof Number n6 ? n6.doubleValue() : 0.0,
                                String.valueOf(fila[7]),
                                String.valueOf(fila[8])
                        ));
                    }
                }
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudieron cargar los pedidos: " + e.getMessage());
            }
        }
        actualizarResumen();
    }

    // Actualiza la etiqueta inferior con la cantidad de pedidos visibles en la tabla.
    private void actualizarResumen() {
        if (lblResumen != null) {
            lblResumen.setText("Pedidos cargados: " + pedidosFiltrados.size());
        }
    }

    @FXML
    // Abre el formulario modal para crear un nuevo pedido y recarga la tabla si se guardó.
    private void handleNuevoPedido() {
        try {
            var resource = getClass().getResource("/com/example/printlab/view/pedido-form.fxml");
            if (resource == null) {
                resource = getClass().getResource("/com/example/printlab3d/pedido-form.fxml");
            }
            if (resource == null) {
                mostrarAlerta(
                        Alert.AlertType.ERROR,
                        "Archivo no encontrado",
                        "No se encontró pedido-form.fxml en resources."
                );
                return;
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            PedidoFormController controller = loader.getController();
            controller.inicializar(clienteRepository);

            Stage stage = new Stage();
            stage.setTitle("Nuevo Pedido de Impresión");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root, 480, 520));
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarPedidos();
            }
        } catch (IOException e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de navegación",
                    "No se pudo abrir el formulario de pedido: " + e.getMessage()
            );
        }
    }

    @FXML
    // Verifica que haya un pedido seleccionado para editar y muestra un aviso mientras se completa su precarga.
    private void handleEditarPedido() {
        PedidoRow seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido de la tabla para editar.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Editar pedido", "Edición del lote " + seleccionado.codigoLote() + " pendiente de conectar.");
    }

    @FXML
    // Avanza el estado del pedido seleccionado en la base de datos y refresca la tabla.
    private void handleAvanzarEstado() {
        PedidoRow seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido para avanzar su estado.");
            return;
        }
        if (printLabController == null) {
            return;
        }

        String siguienteEstado = calcularSiguienteEstado(seleccionado.estado());
        try {
            printLabController.actualizarEstadoImpresion(seleccionado.codigoLote(), siguienteEstado);
            cargarPedidos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Estado actualizado", "El lote " + seleccionado.codigoLote() + " pasó a: " + siguienteEstado);
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudo actualizar el estado: " + e.getMessage());
        }
    }

    // Determina el siguiente estado en el flujo de impresión a partir del estado actual.
    private String calcularSiguienteEstado(String estadoActual) {
        if (estadoActual == null) {
            return "EN_PROCESO";
        }
        return switch (estadoActual.trim().toUpperCase()) {
            case "PENDIENTE", "EN COLA DE REVISIÓN" -> "EN_PROCESO";
            case "EN_PROCESO", "IMPRIMIENDO" -> "COMPLETADO";
            default -> "COMPLETADO";
        };
    }

    @FXML
    // Pide confirmación, elimina el pedido seleccionado por código de lote y actualiza la tabla.
    private void handleEliminarPedido() {
        PedidoRow seleccionado = tblPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un pedido para eliminar.");
            return;
        }
        if (printLabController == null) {
            return;
        }

        Optional<ButtonType> confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pedido con lote " + seleccionado.codigoLote() + "?",
                ButtonType.YES, ButtonType.NO
        ).showAndWait();

        if (confirmacion.isEmpty() || confirmacion.get() != ButtonType.YES) {
            return;
        }

        try {
            printLabController.eliminarImpresion(seleccionado.codigoLote());
            cargarPedidos();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Pedido eliminado", "El lote " + seleccionado.codigoLote() + " fue eliminado.");
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", "No se pudo eliminar el pedido: " + e.getMessage());
        }
    }

    @FXML
    // Abre la ventana modal de gestión de clientes y recarga los pedidos al cerrarla.
    private void handleGestionarClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/printlab/view/cliente-view.fxml"));
            Parent root = loader.load();

            ClienteController controller = loader.getController();
            controller.inicializar(clienteRepository);

            Stage stage = new Stage();
            stage.setTitle("Gestión de Clientes");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root, 700, 480));
            stage.showAndWait();

            cargarPedidos();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de navegación", "No se pudo abrir la gestión de clientes: " + e.getMessage());
        }
    }

    // Muestra un cuadro de diálogo con el tipo, título y mensaje indicados.
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Representa una fila con los datos mostrados en la tabla principal de pedidos.
    public record PedidoRow(
            String codigoLote,
            String nombreProyecto,
            String tipoImpresion,
            String detalleTecnico,
            double peso,
            double tiempoHoras,
            double costoTotal,
            String estado,
            String nombreCliente
    ) {}
}