/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package vista;

import conexion.conexion;
import conexion.Seguridad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Arrays;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;

public class CrearAdministrador {

    public static void main(String[] args) {

        String nombre = JOptionPane.showInputDialog(
            null,
            "Ingrese el nombre del administrador:"
        );

        if (nombre == null || nombre.trim().isEmpty()) {
            return;
        }

        String usuario = JOptionPane.showInputDialog(
            null,
            "Ingrese el nombre de usuario:"
        );

        if (usuario == null || usuario.trim().isEmpty()) {
            return;
        }

        JPasswordField campoPassword = new JPasswordField(15);

        int opcion = JOptionPane.showConfirmDialog(
            null,
            campoPassword,
            "Ingrese la contraseña",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        char[] password = campoPassword.getPassword();

        JPasswordField campoConfirmar = new JPasswordField(15);

        opcion = JOptionPane.showConfirmDialog(
            null,
            campoConfirmar,
            "Confirme la contraseña",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (opcion != JOptionPane.OK_OPTION) {
            Arrays.fill(password, '\0');
            return;
        }

        char[] confirmar = campoConfirmar.getPassword();

        try {

            if (password.length < 10) {
                JOptionPane.showMessageDialog(
                    null,
                    "La contraseña debe tener al menos 10 caracteres."
                );
                return;
            }

            if (!Arrays.equals(password, confirmar)) {
                JOptionPane.showMessageDialog(
                    null,
                    "Las contraseñas no coinciden."
                );
                return;
            }

            try (Connection cn = conexion.conectar()) {

                if (cn == null) {
                    JOptionPane.showMessageDialog(
                        null,
                        "No se pudo conectar con MariaDB."
                    );
                    return;
                }

                String consulta = "SELECT COUNT(*) FROM usuarios";

                try (PreparedStatement ps =
                        cn.prepareStatement(consulta);
                     ResultSet rs = ps.executeQuery()) {

                    rs.next();

                    if (rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(
                            null,
                            "Ya existe un usuario registrado. "
                            + "No se puede crear otro administrador "
                            + "con este procedimiento inicial."
                        );
                        return;
                    }
                }

                String hash = Seguridad.generarHash(password);

                String sql = "INSERT INTO usuarios "
                        + "(nombre, usuario, contrasena_hash, rol, estado) "
                        + "VALUES (?, ?, ?, 'ADMINISTRADOR', 'ACTIVO')";

                try (PreparedStatement ps = cn.prepareStatement(sql)) {

                    ps.setString(1, nombre.trim());
                    ps.setString(2, usuario.trim());
                    ps.setString(3, hash);

                    int resultado = ps.executeUpdate();

                    if (resultado > 0) {
                        JOptionPane.showMessageDialog(
                            null,
                            "¡Administrador registrado correctamente!"
                        );
                    }
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                null,
                "Error al registrar administrador: " + e.getMessage()
            );

        } finally {

            Arrays.fill(password, '\0');
            Arrays.fill(confirmar, '\0');
        }
    }
}

