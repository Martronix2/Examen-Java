package com.example.printlab.controller;

import com.example.printlab.Repository.ClienteRepository;
import com.example.printlab.conexion.ConexionBD;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.Cliente;
import com.example.printlab.model.FilamentoFDM;
import com.example.printlab.model.FilamentoNylon;
import com.example.printlab.model.MaterialImpresion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PrintLabController {
//Llama a clienteDAO.listarTodos() y devuelve la lista completa de Cliente registrados (puede lanzar SQLException).
    private ClienteRepository clienteRepository;

    public PrintLabController() {
    }

    public PrintLabController(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public ClienteRepository getClienteRepository() {
        return clienteRepository;
    }

    public void setClienteRepository(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    // 1. GESTIÓN DE CLIENTES Se Agrega método registrarCliente en PrintLabController para guardar clientes en la base de datos
    public void registrarCliente(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (rut, nombre_completo, numero_telefono, correo) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setInt(3, cliente.getNumeroTelefono());
            ps.setString(4, cliente.getCorreo());
            ps.executeUpdate();
        }
    }

    // se agrega otro metodo para buscar el cliente por rut
    public Cliente buscarClientePorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre_completo, numero_telefono, correo FROM clientes WHERE rut = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getString("rut"),
                            rs.getString("nombre_completo"),
                            rs.getInt("numero_telefono"),
                            rs.getString("correo")
                    );
                }
            }
        }
        return null;
    }

    // 2. GESTIÓN DE IMPRESIONES (POLIMORFISMO)
    // registrarImpresion(MaterialImpresion impresion): Valida que la orden y su cliente existan, ejecuta verificarViabilidadModelo()
    // para comprobar restricciones (como warping), calcula costoTotal según el material (FDM o Nylon) y guarda el registro completo en la tabla impresiones usando PreparedStatement ).
    public void registrarImpresion(MaterialImpresion impresion) throws SQLException {
        if (impresion == null || impresion.getCliente() == null) {
            throw new ValidacionException("La orden de impresión y su cliente son obligatorios.");
        }

        // 1. Ejecuta la validación de viabilidad de IValidable (ej. riesgo de warping en ABS)
        impresion.verificarViabilidadModelo();

        // 2. Calcula el costo total según la subclase (FDM o Nylon)
        double costoTotal = impresion.calcularCostoTotal();

        String sql = """
                INSERT INTO impresiones (
                    codigo_lote, nombre_proyecto, tipo_impresion, peso_estimado,
                    tiempo_horas, estado_impresion, detalle_tecnico, costo_total, cliente_rut
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, impresion.getCodigoLote());
            ps.setString(2, impresion.getNombreProyecto());
            ps.setString(3, impresion.getTipoFilamento()); // se agrego un metodo en material impresion
            ps.setDouble(4, impresion.getPesoEstimado());
            ps.setDouble(5, impresion.getTiempoHoras());
            ps.setString(6, impresion.getEstadoImpresion() != null ? impresion.getEstadoImpresion() : "PENDIENTE");
            ps.setString(7, impresion.getDetalleTecnico());
            ps.setDouble(8, costoTotal);
            ps.setString(9, impresion.getCliente().getRut());

            ps.executeUpdate();
        }
    }

    // actualizarEstadoImpresion(String codigoLote, String nuevoEstado): Verifica que el nuevo estado no esté vacío y actualiza estado_impresion
    // en la tabla impresiones filtrando por codigo_lote. Si no modifica ninguna fila (filasAfectadas == 0), lanza una ValidacionException.
    public void actualizarEstadoImpresion(String codigoLote, String nuevoEstado) throws SQLException {
        if (nuevoEstado == null || nuevoEstado.trim().isEmpty()) {
            throw new ValidacionException("El nuevo estado no puede estar vacío.");
        }

        String sql = "UPDATE impresiones SET estado_impresion = ? WHERE codigo_lote = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.trim());
            ps.setString(2, codigoLote.trim());

            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new ValidacionException("No se encontró ninguna impresión con el código de lote: " + codigoLote);
            }
        }
    }

    // eliminarImpresion(String codigoLote): Borra de la tabla impresiones el registro cuyo codigo_lote coincida
    // (sin espacios extra) y lanza una ValidacionException si no existía ningún lote con ese código.
    public void eliminarImpresion(String codigoLote) throws SQLException {
        String sql = "DELETE FROM impresiones WHERE codigo_lote = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoLote.trim());
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new ValidacionException("No se encontró el lote " + codigoLote + " para eliminar.");
            }
        }
    }

    // Devuelve los datos listos para llenar una JTable o mostrar por consola
    public List<Object[]> listarImpresionesParaTabla() throws SQLException {
        List<Object[]> filas = new ArrayList<>();
        String sql = """
                SELECT i.codigo_lote, i.nombre_proyecto, i.tipo_impresion, i.detalle_tecnico,
                       i.peso_estimado, i.tiempo_horas, i.costo_total, i.estado_impresion, c.nombre_completo
                FROM impresiones i
                INNER JOIN clientes c ON i.cliente_rut = c.rut
                ORDER BY i.codigo_lote
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                filas.add(new Object[]{
                        rs.getString("codigo_lote"),
                        rs.getString("nombre_proyecto"),
                        rs.getString("tipo_impresion"),
                        rs.getString("detalle_tecnico"),
                        rs.getDouble("peso_estimado"),
                        rs.getDouble("tiempo_horas"),
                        rs.getDouble("costo_total"),
                        rs.getString("estado_impresion"),
                        rs.getString("nombre_completo")
                });
            }
        }
        return filas;
    }
}