/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conexion {

    // Datos de conexion a MySQL
    private static final String URL =
            "jdbc:mysql://localhost:3310/transportes_adan_cindy(2)"
            + "?useSSL=false&serverTimezone=UTC";

    private static final String USUARIO = "root";
    private static final String CONTRASENA = "";

    public static Connection conectar() {

        Connection conexion = null;

        try {

            // Cargar el controlador JDBC
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establecer conexion
            conexion = DriverManager.getConnection(
                    URL, USUARIO, CONTRASENA
            );

            System.out.println(
                    "CONEXION EXITOSA A LA BASE DE DATOS"
            );

        } catch (ClassNotFoundException e) {

            System.out.println(
                    "ERROR: No se encontro el controlador JDBC"
            );

            System.out.println(e.getMessage());

        } catch (SQLException e) {

            System.out.println(
                    "ERROR AL CONECTAR CON MYSQL"
            );

            System.out.println(e.getMessage());
        }

        return conexion;
    }
}
