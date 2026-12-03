/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL =
        "jdbc:sqlserver://localhost:1433;"
        + "databaseName=BeautyCenterDB;" 
        + "user=sa;"
        + "password=DesarrolloMovil2;"
        + "encrypt=true;"
        + "trustServerCertificate=true;"
        + "loginTimeout=30;";

   
    static {
        try {
            // Forzamos la carga del driver de SQL Server
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            System.out.println("✅ Driver de SQL Server cargado correctamente.");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Error: No se encontró el driver de SQL Server.");
            e.printStackTrace();
        }
    }

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // Opcional: mantén getConnection() como alias para compatibilidad
    public static Connection getConnection() throws SQLException {
        return getConexion();
    }

    public static void main(String[] args) {
        try (Connection c = getConexion()) {
            System.out.println("✅ Conexión exitosa a: " + c.getCatalog());
            System.out.println("Servidor: " + c.getMetaData().getURL());
        } catch (SQLException e) {
            System.err.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}