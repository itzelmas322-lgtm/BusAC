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
import modelo.Asiento;
import modelo.Ruta;
import modelo.Viaje;
/**
 *
 * @author Cindy
 */
public class ViajeControlador {
    public List<Ruta> listarRutasActivas() {
        List<Ruta> lista = new ArrayList<>();
        String sql = "SELECT id_ruta, origen, destino, distancia_km, precio, duracion_minutos, estado "
                   + "FROM rutas WHERE estado = 'ACTIVA' OR estado = 'ACTIVO'";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Ruta r = new Ruta();
                r.setIdRuta(rs.getInt("id_ruta"));
                r.setOrigen(rs.getString("origen"));
                r.setDestino(rs.getString("destino"));
                r.setDistanciaKm(rs.getDouble("distancia_km"));
                r.setPrecio(rs.getDouble("precio"));
                r.setDuracionMinutos(rs.getInt("duracion_minutos"));
                r.setEstado(rs.getString("estado"));
                lista.add(r);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar rutas: " + e.getMessage());
        }
        return lista;
    }

    public List<Viaje> listarViajesProgramados() {
        List<Viaje> lista = new ArrayList<>();
        String sql = "SELECT id_viaje, id_ruta, id_autobus, id_conductor, fecha_salida, fecha_llegada, estado "
                   + "FROM viajes WHERE estado = 'PROGRAMADO' ORDER BY fecha_salida ASC";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Viaje v = new Viaje();
                v.setIdViaje(rs.getInt("id_viaje"));
                v.setIdRuta(rs.getInt("id_ruta"));
                v.setIdAutobus(rs.getInt("id_autobus"));
                v.setIdConductor(rs.getInt("id_conductor"));
                v.setFechaSalida(rs.getTimestamp("fecha_salida"));
                v.setFechaLlegada(rs.getTimestamp("fecha_llegada"));
                v.setEstado(rs.getString("estado"));
                lista.add(v);
            }
        } catch (SQLException e) {
            System.out.println("Error al listar viajes: " + e.getMessage());
        }
        return lista;
    }

    public boolean registrarViaje(Viaje v) {
        String sql = "INSERT INTO viajes (id_ruta, id_autobus, id_conductor, fecha_salida, fecha_llegada, estado) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, v.getIdRuta());
            ps.setInt(2, v.getIdAutobus());
            ps.setInt(3, v.getIdConductor());
            ps.setTimestamp(4, v.getFechaSalida());
            ps.setTimestamp(5, v.getFechaLlegada());
            ps.setString(6, v.getEstado() != null ? v.getEstado() : "PROGRAMADO");

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar viaje: " + e.getMessage());
            return false;
        }
    }

    public List<Asiento> listarAsientosDisponibles(int idViaje, int idAutobus) {
        List<Asiento> disponibles = new ArrayList<>();
        String sql = "SELECT a.id_asiento, a.id_autobus, a.numero "
                   + "FROM asientos a "
                   + "WHERE a.id_autobus = ? "
                   + "AND a.id_asiento NOT IN ( "
                   + "   SELECT b.id_asiento FROM boletos b "
                   + "   WHERE b.id_viaje = ? AND b.asiento_activo IS NOT NULL "
                   + ") ORDER BY a.numero ASC";

        try (Connection con = conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAutobus);
            ps.setInt(2, idViaje);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Asiento a = new Asiento();
                    a.setIdAsiento(rs.getInt("id_asiento"));
                    a.setIdAutobus(rs.getInt("id_autobus"));
                    a.setNumero(rs.getInt("numero"));
                    disponibles.add(a);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener asientos disponibles: " + e.getMessage());
        }
        return disponibles;
    }
}
