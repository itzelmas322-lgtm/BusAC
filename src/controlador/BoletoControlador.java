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
import java.util.ArrayList;
import java.util.List;
import modelo.Boleto;
/**
 *
 * @author Cindy
 */
public class BoletoControlador {
    public boolean registrarBoleto(Boleto b) {
        String sql = "INSERT INTO boletos (id_venta, id_pasajero, id_viaje, id_autobus, id_asiento, precio, estado, asiento_activo) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, b.getIdVenta());
            ps.setInt(2, b.getIdPasajero());
            ps.setInt(3, b.getIdViaje());
            ps.setInt(4, b.getIdAutobus());
            ps.setInt(5, b.getIdAsiento());
            ps.setDouble(6, b.getPrecio());
            ps.setString(7, b.getEstado() != null ? b.getEstado() : "VENDIDO");
            ps.setObject(8, b.getAsientoActivo() != null ? b.getAsientoActivo() : b.getIdAsiento());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar boleto: " + e.getMessage());
            return false;
        }
    }

    public boolean cancelarBoleto(int idBoleto) {
        String sql = "UPDATE boletos SET estado = 'CANCELADO', asiento_activo = NULL WHERE id_boleto = ?";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idBoleto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al cancelar boleto: " + e.getMessage());
            return false;
        }
    }

    public List<Boleto> listarBoletosPorViaje(int idViaje) {
        List<Boleto> lista = new ArrayList<>();
        String sql = "SELECT id_boleto, id_venta, id_pasajero, id_viaje, id_autobus, id_asiento, precio, estado, asiento_activo "
                   + "FROM boletos WHERE id_viaje = ?";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idViaje);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Boleto b = new Boleto();
                    b.setIdBoleto(rs.getInt("id_boleto"));
                    b.setIdVenta(rs.getInt("id_venta"));
                    b.setIdPasajero(rs.getInt("id_pasajero"));
                    b.setIdViaje(rs.getInt("id_viaje"));
                    b.setIdAutobus(rs.getInt("id_autobus"));
                    b.setIdAsiento(rs.getInt("id_asiento"));
                    b.setPrecio(rs.getDouble("precio"));
                    b.setEstado(rs.getString("estado"));
                    int activo = rs.getInt("asiento_activo");
                    b.setAsientoActivo(rs.wasNull() ? null : activo);
                    lista.add(b);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar boletos: " + e.getMessage());
        }
        return lista;
    }
}
