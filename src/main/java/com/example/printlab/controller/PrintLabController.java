package com.example.printlab.controller;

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
}