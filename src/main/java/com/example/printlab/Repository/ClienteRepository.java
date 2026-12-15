package com.example.printlab.Repository;

import com.example.printlab.Dao.IClienteDAO;
import com.example.printlab.exception.ValidacionException;
import com.example.printlab.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public class ClienteRepository {
    private final IClienteDAO clienteDAO;

    public ClienteRepository(IClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public List<Cliente> obtenerTodos() throws SQLException {
        //devuelve toda la lista de la BD
        return clienteDAO.listarTodos();
    }

    public void registrar(Cliente cliente) throws SQLException, ValidacionException {
        //llama al metodo .existeRut para comprobar a partir de un boolean si existe o no existe el rut dentro de la BD
        if (clienteDAO.existeRut(cliente.getRut())) {
            throw new ValidacionException("Ya existe un cliente registrado con el RUT " + cliente.getRut());
        }
        //Si no encuentra ningun rut registrado en la BD se registra el nuevo cliente
        clienteDAO.insertar(cliente);
    }

    public void actualizar(Cliente cliente) throws SQLException {
        //actualiza el cliente utilizando el metodo del DAO
        clienteDAO.actualizar(cliente);
    }

    public void eliminar(String rut) throws SQLException {
        //elimina toda las columnas donde coinsida el rut
        clienteDAO.eliminar(rut);
    }
}
