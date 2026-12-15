package com.example.printlab.Dao;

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

public class PedidoMySQLDAO implements IPedidoDAO {

    @Override
    public List<MaterialImpresion> obtenerTodos() throws ValidacionException{
        List<MaterialImpresion> materialImpresion = new ArrayList<>();
        final String sql = "SELECT * FROM pedidos";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery())
        {
            while (rs.next())
            {
                MaterialImpresion bici = obtenerBicicleta(rs);

                if (bici == null)
                {
                    continue;
                }

                bicicletas.add(bici);
            }

            return bicicletas;
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }

        return null;
    }

    //ELIMINAR DE BD
    @Override
    public void eliminar(String codigoLote) throws SQLException {
        //CODIGO SQL
        String sql = "DELETE FROM pedidos WHERE codigo_lote = ?";
        //Intenta conectarse
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigoLote);
            ps.executeUpdate();
        }
    }

}
