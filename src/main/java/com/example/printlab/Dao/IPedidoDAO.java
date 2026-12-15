package com.example.printlab.Dao;


import com.example.printlab.model.MaterialImpresion;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IPedidoDAO {
    List<MaterialImpresion> listarTodos() throws SQLException;
    Optional<MaterialImpresion> buscarPorCodigo(String codigoLote) throws SQLException;
    boolean insertar(MaterialImpresion pedido) throws SQLException;
    boolean actualizar(MaterialImpresion pedido) throws SQLException;
    boolean actualizarEstado(String codigoLote, String nuevoEstado) throws SQLException;
    boolean eliminar(String codigoLote) throws SQLException;
    int contarActivosPorCliente(String rutCliente) throws SQLException;
    int contarSinEntregarPorTipo(String tipoImpresion) throws SQLException;
}