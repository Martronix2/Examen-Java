package com.example.printlab.controller;

import com.example.printlab.Repository.ClienteRepository;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.Cliente;
import com.example.printlab.model.FilamentoFDM;
import com.example.printlab.model.FilamentoNylon;
import com.example.printlab.model.FilamentoSLA;
import com.example.printlab.model.MaterialImpresion;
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
    private PrintLabController printLabController;
    private boolean guardadoExitoso = false;

    // Recibe el repositorio de clientes, inicializa el controlador de dominio y carga los clientes.
    public void inicializar(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
        this.printLabController = new PrintLabController(this.clienteRepository);
        cargarClientes();
    }

    // Indica si el pedido llegó a guardarse correctamente antes de cerrar la ventana.
    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    @FXML
    // Configura las opciones de tecnología, el cambio dinámico de campos y el formato de clientes.
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("FDM", "SLA", "NYLON"));
        cmbTipo.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> actualizarCamposEspecificos(newVal)
        );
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

    // Adapta las etiquetas, listas válidas y ayudas según se elija FDM, SLA o NYLON.
    private void actualizarCamposEspecificos(String tipo) {
        if ("SLA".equals(tipo)) {
            lblEsp1.setText("Resina:");
            cmbEsp1.setItems(FXCollections.observableArrayList(FilamentoSLA.RESINAS_VALIDAS));
            lblEsp2.setText("Resolución (25-100 µm):");
            txtEsp2.setPromptText("Ej: 50");
        } else if ("NYLON".equals(tipo)) {
            lblEsp1.setText("Refuerzo de fibra:");
            cmbEsp1.setItems(FXCollections.observableArrayList(FilamentoNylon.REFUERZOS_VALIDOS));
            lblEsp2.setText("Resistencia térmica (80-180 °C):");
            txtEsp2.setPromptText("Ej: 150");
        } else {
            lblEsp1.setText("Material:");
            cmbEsp1.setItems(FXCollections.observableArrayList(FilamentoFDM.MATERIALES_VALIDOS));
            lblEsp2.setText("Relleno (10-100%):");
            txtEsp2.setPromptText("Ej: 20");
        }

        if (!cmbEsp1.getItems().isEmpty()) {
            cmbEsp1.getSelectionModel().selectFirst();
        }
    }

    // Consulta los clientes desde ClienteRepository y puebla el ComboBox correspondiente.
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
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    "No se pudieron cargar los clientes: " + e.getMessage()
            );
        }
    }

    @FXML
    // Valida los campos, instancia el modelo correspondiente y registra el pedido en base de datos.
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

            if (peso < 10 || peso > 5000) {
                throw new ValidacionException("El peso estimado debe estar entre 10 y 5.000 gramos.");
            }
            if (tiempo < 0.1 || tiempo > 72) {
                throw new ValidacionException("El tiempo debe estar entre 0.1 y 72 h.");
            }

            String estadoInicial = "PENDIENTE";
            MaterialImpresion impresion = switch (tipo) {
                case "SLA" -> new FilamentoSLA(
                        lote, proyecto, peso, tiempo, estadoInicial, cliente,
                        (int) Math.round(extra), variante
                );
                case "NYLON" -> new FilamentoNylon(
                        lote, proyecto, peso, tiempo, estadoInicial, cliente,
                        (int) Math.round(extra), variante
                );
                default -> {
                    if (extra < 10 || extra > 100) {
                        throw new ValidacionException("El relleno en FDM debe estar entre 10% y 100%.");
                    }
                    yield new FilamentoFDM(
                            lote, proyecto, peso, tiempo, estadoInicial, cliente,
                            variante, extra
                    );
                }
            };

            if (printLabController == null) {
                printLabController = new PrintLabController(clienteRepository);
            }

            printLabController.registrarImpresion(impresion);
            guardadoExitoso = true;
            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarAlerta(
                    Alert.AlertType.WARNING,
                    "Formato numérico",
                    "Revisa peso, tiempo y parámetro numérico."
            );
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarAlerta(
                    Alert.AlertType.ERROR,
                    "Error de base de datos",
                    "No se pudo guardar el pedido: " + e.getMessage()
            );
        }
    }

    @FXML
    // Cierra el formulario sin guardar cambios.
    private void handleCancelar() {
        cerrarVentana();
    }

    // Obtiene el Stage actual del formulario y lo cierra.
    private void cerrarVentana() {
        Stage stage = (Stage) txtLote.getScene().getWindow();
        stage.close();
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