package com.example.printlab.controller;

import com.example.printlab.conexion.ConexionBD;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.Cliente;
import com.example.printlab.model.MaterialImpresion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PrintLabController {

    // 1. GESTIÓN DE CLIENTES
    // Agrega método para registrar para guardarlas en la base de dotos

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


}
