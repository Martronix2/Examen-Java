package com.example.printlab.Dao;

import com.example.printlab.conexion.ConexionBD;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PedidoMySQLDAO implements IPedidoDAO {

    private static final String SELECT_BASE = """
            SELECT p.codigo_lote, p.tipo_impresion, p.nombre_proyecto, p.peso_gramos,
                   p.tiempo_horas, p.estado,
                   c.rut, c.nombre_completo, c.telefono, c.correo,
                   f.material, f.porcentaje_relleno,
                   s.resolucion_micras, s.tipo_resina,
                   n.resistencia_termica, n.refuerzo_fibra
            FROM pedidos p
            INNER JOIN clientes c ON p.cliente_rut = c.rut
            LEFT JOIN pedidos_fdm f ON p.codigo_lote = f.codigo_lote
            LEFT JOIN pedidos_sla s ON p.codigo_lote = s.codigo_lote
            LEFT JOIN pedidos_nylon n ON p.codigo_lote = n.codigo_lote
            """;

    @Override
    public List<MaterialImpresion> listarTodos() throws SQLException {
        List<MaterialImpresion> lista = new ArrayList<>();
        String sql = SELECT_BASE + " ORDER BY p.codigo_lote";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPedido(rs));
            }
        }
        return lista;
    }

    @Override
    public Optional<MaterialImpresion> buscarPorCodigo(String codigoLote) throws SQLException {
        String sql = SELECT_BASE + " WHERE p.codigo_lote = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoLote);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearPedido(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean insertar(MaterialImpresion pedido) throws SQLException {
        String sqlBase = """
                INSERT INTO pedidos (codigo_lote, tipo_impresion, nombre_proyecto, peso_gramos,
                                     tiempo_horas, estado, cliente_rut)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlBase)) {
                ps.setString(1, pedido.getCodigoLote());
                ps.setString(2, pedido.getTipoFilamento());
                ps.setString(3, pedido.getNombreProyecto());
                ps.setDouble(4, pedido.getPesoEstimado());
                ps.setDouble(5, pedido.getTiempoHoras());
                ps.setString(6, pedido.getEstadoImpresion());
                ps.setString(7, pedido.getCliente().getRut());
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            insertarSubtipo(conn, pedido);
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            ConexionBD.closeConnection(conn);
        }
    }

    @Override
    public boolean actualizar(MaterialImpresion pedido) throws SQLException {
        String sqlBase = """
                UPDATE pedidos SET nombre_proyecto = ?, peso_gramos = ?, tiempo_horas = ?,
                                   estado = ?, cliente_rut = ?
                WHERE codigo_lote = ?
                """;
        Connection conn = null;
        try {
            conn = ConexionBD.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlBase)) {
                ps.setString(1, pedido.getNombreProyecto());
                ps.setDouble(2, pedido.getPesoEstimado());
                ps.setDouble(3, pedido.getTiempoHoras());
                ps.setString(4, pedido.getEstadoImpresion());
                ps.setString(5, pedido.getCliente().getRut());
                ps.setString(6, pedido.getCodigoLote());
                if (ps.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            actualizarSubtipo(conn, pedido);
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            ConexionBD.closeConnection(conn);
        }
    }

/////////////////////////////
    @Override
    public boolean actualizarEstado(String codigoLote, String nuevoEstado) throws SQLException {
        String sql = "UPDATE pedidos SET estado = ? WHERE codigo_lote = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigoLote);
            return ps.executeUpdate() > 0;
        }
    }

    /////////////////////////////////////////////////////
    @Override
    public boolean eliminar(String codigoLote) throws SQLException {
        String sql = "DELETE FROM pedidos WHERE codigo_lote = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoLote);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public int contarActivosPorCliente(String rutCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedidos WHERE cliente_rut = ? AND estado <> 'COMPLETADO'";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rutCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int contarSinEntregarPorTipo(String tipoImpresion) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedidos WHERE tipo_impresion = ? AND estado <> 'ENTREGADO'";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipoImpresion);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void insertarSubtipo(Connection conn, MaterialImpresion pedido) throws SQLException {
        if (pedido instanceof FilamentoFDM fdm) {
            String sql = "INSERT INTO pedidos_fdm (codigo_lote, material, porcentaje_relleno) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, fdm.getCodigoLote());
                ps.setString(2, fdm.getTipoMaterial());
                ps.setDouble(3, fdm.getPorcentajeRelleno());
                ps.executeUpdate();
            }
        } else if (pedido instanceof FilamentoSLA sla) {
            String sql = "INSERT INTO pedidos_sla (codigo_lote, resolucion_micras, tipo_resina) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, sla.getCodigoLote());
                ps.setInt(2, sla.getResolucionMicras());
                ps.setString(3, sla.getTipoResina());
                ps.executeUpdate();
            }
        } else if (pedido instanceof FilamentoNylon nyl) {
            String sql = "INSERT INTO pedidos_nylon (codigo_lote, resistencia_termica, refuerzo_fibra) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nyl.getCodigoLote());
                ps.setInt(2, nyl.getResistenciaTermica());
                ps.setString(3, nyl.getRefuerzoFibra());
                ps.executeUpdate();
            }
        }
    }

    private void actualizarSubtipo(Connection conn, MaterialImpresion pedido) throws SQLException {
        if (pedido instanceof FilamentoFDM fdm) {
            String sql = "UPDATE pedidos_fdm SET material = ?, porcentaje_relleno = ? WHERE codigo_lote = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, fdm.getTipoMaterial());
                ps.setDouble(2, fdm.getPorcentajeRelleno());
                ps.setString(3, fdm.getCodigoLote());
                ps.executeUpdate();
            }
        } else if (pedido instanceof FilamentoSLA sla) {
            String sql = "UPDATE pedidos_sla SET resolucion_micras = ?, tipo_resina = ? WHERE codigo_lote = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, sla.getResolucionMicras());
                ps.setString(2, sla.getTipoResina());
                ps.setString(3, sla.getCodigoLote());
                ps.executeUpdate();
            }
        } else if (pedido instanceof FilamentoNylon nyl) {
            String sql = "UPDATE pedidos_nylon SET resistencia_termica = ?, refuerzo_fibra = ? WHERE codigo_lote = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, nyl.getResistenciaTermica());
                ps.setString(2, nyl.getRefuerzoFibra());
                ps.setString(3, nyl.getCodigoLote());
                ps.executeUpdate();
            }
        }
    }

    private MaterialImpresion mapearPedido(ResultSet rs) throws SQLException {
        try {
            Cliente cliente = new Cliente(
                    rs.getString("rut"),
                    rs.getString("nombre_completo"),
                    rs.getInt("telefono"),
                    rs.getString("correo")
            );
            String codigo = rs.getString("codigo_lote");
            String tipo = rs.getString("tipo_impresion");
            String proyecto = rs.getString("nombre_proyecto");
            double peso = rs.getDouble("peso_gramos");
            double tiempo = rs.getDouble("tiempo_horas");
            String estado = rs.getString("estado");

            return switch (tipo) {
                case "FDM" -> new FilamentoFDM(codigo, proyecto, peso, tiempo, estado, cliente,
                        rs.getString("material"), rs.getDouble("porcentaje_relleno"));
                case "SLA" -> new FilamentoSLA(codigo, proyecto, peso, tiempo, estado, cliente,
                        rs.getInt("resolucion_micras"), rs.getString("tipo_resina"));
                case "NYL" -> new FilamentoNylon(codigo, proyecto, peso, tiempo, estado, cliente,
                        rs.getInt("resistencia_termica"), rs.getString("refuerzo_fibra"));
                default -> throw new SQLException("Tipo de impresión desconocido: " + tipo);
            };
        } catch (ValidacionException e) {
            throw new SQLException("Error al mapear pedido desde BD: " + e.getMessage(), e);
        }
    }
}