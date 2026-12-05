/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package conexion;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        System.out.println(
                "=================================="
        );

        System.out.println(
                "TRANSPORTES ADAN & CINDY"
        );

        System.out.println(
                "PRUEBA DE CONEXION A MYSQL"
        );

        System.out.println(
                "=================================="
        );

        try (Connection cn = conexion.conectar()) {

            if (cn != null && !cn.isClosed()) {

                System.out.println(
                        "BASE DE DATOS CONECTADA CORRECTAMENTE"
                );

                DatabaseMetaData datos = cn.getMetaData();

                System.out.println(
                        "Motor: " + datos.getDatabaseProductName()
                );

                System.out.println(
                        "Version: " + datos.getDatabaseProductVersion()
                );

                System.out.println(
                        "Base de datos: "
                        + cn.getCatalog()
                );

            } else {

                System.out.println(
                        "NO SE PUDO ESTABLECER LA CONEXION"
                );
            }

        } catch (SQLException e) {

            System.out.println(
                    "ERROR AL VERIFICAR LA CONEXION"
            );

            System.out.println(e.getMessage());
        }
    }
}
