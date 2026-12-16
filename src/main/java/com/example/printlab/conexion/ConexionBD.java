package com.example.printlab.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {


    private static final String URL = "jdbc:mysql://localhost:3306/printlab_3d";
    private static final String USUARIO = "root";
    private static final String CLAVE = "caca123";

    private ConexionBD() {
        // Evita instanciación
    }
    //Connecta a la base de datos
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    //Cierra la conexion con la BD
    public static void closeConnection(Connection conn) {
        //Si la conexion es distinta de null intenta cerrar la conexion
        if (conn != null) {
            try {
                conn.close();
                //Si la desconexion falla arroja un mensaje por el terminal
            } catch (SQLException e) {
                System.out.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
