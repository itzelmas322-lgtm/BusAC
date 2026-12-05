/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controlador;
    import conexion.conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import modelo.Usuario;
/**
 *
 * @author Cindy
 */
public class LoginControlador {

    public Usuario validarLogin(String usuarioIngresado, String contrasenaIngresada) {
        String sql = "SELECT id_usuario, nombre, usuario, contrasena_hash, rol, estado "
                   + "FROM usuarios WHERE usuario = ? AND estado = 'ACTIVO'";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuarioIngresado);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashGuardado = rs.getString("contrasena_hash");

                    // Comparación directa si guardas texto o hash; ajusta si usas un método de Seguridad
                    if (hashGuardado != null && (hashGuardado.equals(contrasenaIngresada)
                            || verificarConSeguridad(contrasenaIngresada, hashGuardado))) {

                        Usuario u = new Usuario();
                        u.setIdUsuario(rs.getInt("id_usuario"));
                        u.setNombre(rs.getString("nombre"));
                        u.setUsuario(rs.getString("usuario"));
                        u.setContrasenaHash(hashGuardado);
                        u.setRol(rs.getString("rol"));
                        u.setEstado(rs.getString("estado"));
                        return u;
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al validar login: " + e.getMessage());
        }
        return null;
    }

    private boolean verificarConSeguridad(String plana, String hash) {
        try {
            // Si en Seguridad.java tienes algún método estático como verificarPassword(plana, hash),
            // puedes llamarlo aquí; por ahora devuelve false si no aplica.
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean registrarUsuario(Usuario u) {
        String sql = "INSERT INTO usuarios (nombre, usuario, contrasena_hash, rol, estado) VALUES (?, ?, ?, ?, ?)";

           try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getNombre());
            ps.setString(2, u.getUsuario());
            ps.setString(3, u.getContrasenaHash());
            ps.setString(4, u.getRol());
            ps.setString(5, u.getEstado() != null ? u.getEstado() : "ACTIVO");

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar usuario: " + e.getMessage());
            return false;
        }
    }
}
