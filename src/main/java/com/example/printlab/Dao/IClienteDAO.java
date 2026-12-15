package com.example.printlab.Dao;

import com.example.printlab.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface IClienteDAO {
    List<Cliente> listarTodos() throws SQLException;
    void insertar(Cliente cliente) throws SQLException;
    void actualizar(Cliente cliente) throws SQLException;
    void eliminar(String rut) throws SQLException;
    boolean existeRut(String rut) throws SQLException;
}