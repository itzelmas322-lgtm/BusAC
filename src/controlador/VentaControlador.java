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
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.Pago;
import modelo.Venta;
/**
 *
 * @author Cindy
 */
public class VentaControlador {
    public int registrarVenta(Venta v) {
        String sql = "INSERT INTO ventas (id_usuario, fecha, total, estado) VALUES (?, NOW(), ?, ?)";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, v.getIdUsuario());
            ps.setDouble(2, v.getTotal());
            ps.setString(3, v.getEstado() != null ? v.getEstado() : "COMPLETADA");

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al registrar venta: " + e.getMessage());
        }
        return -1;
    }

    public boolean registrarPago(Pago p) {
        String sql = "INSERT INTO pagos (id_venta, fecha, monto, metodo, referencia, recibido, cambio) "
                   + "VALUES (?, NOW(), ?, ?, ?, ?, ?)";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getIdVenta());
            ps.setDouble(2, p.getMonto());
            ps.setString(3, p.getMetodo());
            ps.setString(4, p.getReferencia());
            ps.setDouble(5, p.getRecibido());
            ps.setDouble(6, p.getCambio());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar pago: " + e.getMessage());
            return false;
        }
    }

    public List<Venta> listarVentas() {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT id_venta, id_usuario, fecha, total, estado FROM ventas ORDER BY fecha DESC";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Venta v = new Venta();
                v.setIdVenta(rs.getInt("id_venta"));
                v.setIdUsuario(rs.getInt("id_usuario"));
                v.setFecha(rs.getTimestamp("fecha"));
                v.setTotal(rs.getDouble("total"));
                v.setEstado(rs.getString("estado"));
                lista.add(v);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar ventas: " + e.getMessage());
        }
        return lista;
    }
}
