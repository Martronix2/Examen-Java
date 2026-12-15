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

    //Crea una lista y le agrega la información obtenida de la base de datos
    @Override
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        //Codigo SQL que selecciona las columnas de la tabla clientes
        String sql = "SELECT rut, nombre_completo, telefono, correo FROM clientes ORDER BY nombre_completo";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             //el executeQuery es quien quien ejecuta la consulta
             ResultSet rs = ps.executeQuery()) {
            //el resultsSet es quien obtiene los datos de la consulta que luego se van agregando a la lista
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        }
        //retorna la lista creada
        return lista;
    }

    @Override
    public boolean existeRut(String rut) throws SQLException {
        //Busca en la tabla clientes si hay un rut = al String que le ingresamos
        String sql = "SELECT rut FROM clientes WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            //cambia el ? por lo que tenga el String rut para generar la consulta
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                //Si obtiene resultados al momento de ejecutar rs.next(); devuelve true
                //Si no encuentra nada false
                return rs.next();
            }
        }
    }



    @Override
    public void insertar(Cliente cliente) throws SQLException {
        //Codigo SQL que pobla la tabla cliente
        String sql = "INSERT INTO clientes (rut, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            /* Obtiene los datos del cliente que le hemos entregado para que utilizando los getters
                los agregue dentro la BD reemplazando los ? */
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setInt(3, cliente.getNumeroTelefono());
            ps.setString(4, cliente.getCorreo());

            ps.executeUpdate();
        }
    }



    @Override
    public void actualizar(Cliente cliente) throws SQLException {
        //actualiza los datos del cliente donde coinsida el rut
        String sql = "UPDATE clientes SET nombre_completo = ?, telefono = ?, correo = ? WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            //Obtiene los datos a remplazar con los getters
            ps.setString(1, cliente.getNombreCompleto());
            ps.setInt(2, cliente.getNumeroTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getRut());
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(String rut) throws SQLException {
        //elimina toda las columnas donde coinsida el rut
        String sql = "DELETE FROM clientes WHERE rut = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rut);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        try {
            //crea un Cliente a partir de los datos obtenidos de la columna actual del rs
            //Utilizado para mostrar la lista con los clientes
            return new Cliente(
                    rs.getString("rut"),
                    rs.getString("nombre_completo"),
                    rs.getInt("telefono"),
                    rs.getString("correo")
            );
        //Captura cualquier error que de al intentar construir el objeto y lo relanza como SQLException
        } catch (ValidacionException e) {
            throw new SQLException("Datos corruptos en tabla clientes: " + e.getMessage(), e);
        }
    }
}