package com.example.printlab.Dao;

import com.example.printlab.conexion.ConexionBD;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteMySQLDAO implements IClienteDAO {

    // Consulta todos los clientes ordenados por nombre y los transforma en objetos Cliente.
    @Override
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM clientes ORDER BY nombre_completo";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        }
        return lista;
    }

    // Verifica si ya existe un registro en la tabla clientes con el RUT indicado.
    @Override
    public boolean existeRut(String rut) throws SQLException {
        String sql = "SELECT rut FROM clientes WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Inserta un nuevo cliente en la tabla clientes de MySQL.
    @Override
    public void insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setInt(3, cliente.getNumeroTelefono());
            ps.setString(4, cliente.getCorreo());

            ps.executeUpdate();
        }
    }

    // Actualiza nombre, teléfono y correo de un cliente existente según su RUT.
    @Override
    public void actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre_completo = ?, telefono = ?, correo = ? WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombreCompleto());
            ps.setInt(2, cliente.getNumeroTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getRut());

            ps.executeUpdate();
        }
    }

    // Elimina de la base de datos el cliente correspondiente al RUT entregado.
    @Override
    public void eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM clientes WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
            ps.executeUpdate();
        }
    }

    // Convierte la fila actual del ResultSet en un objeto Cliente validado.
    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        try {
            return new Cliente(
                    rs.getString("rut"),
                    rs.getString("nombre_completo"),
                    rs.getInt("telefono"),
                    rs.getString("correo")
            );
        } catch (ValidacionException e) {
            throw new SQLException("Datos corruptos en tabla clientes: " + e.getMessage(), e);
        }
    }
}