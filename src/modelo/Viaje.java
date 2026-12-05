/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import java.sql.Timestamp;
/**
 *
 * @author Cindy
 */
public class Viaje {
    private int idViaje;
    private int idRuta;
    private int idAutobus;
    private int idConductor;
    private Timestamp fechaSalida;
    private Timestamp fechaLlegada;
    private String estado;

    public Viaje() {
    }

    public Viaje(int idViaje, int idRuta, int idAutobus, int idConductor, Timestamp fechaSalida, Timestamp fechaLlegada, String estado) {
        this.idViaje = idViaje;
        this.idRuta = idRuta;
        this.idAutobus = idAutobus;
        this.idConductor = idConductor;
        this.fechaSalida = fechaSalida;
        this.fechaLlegada = fechaLlegada;
        this.estado = estado;
    }

    public int getIdViaje() { return idViaje; }
    public void setIdViaje(int idViaje) { this.idViaje = idViaje; }

    public int getIdRuta() { return idRuta; }
    public void setIdRuta(int idRuta) { this.idRuta = idRuta; }

    public int getIdAutobus() { return idAutobus; }
    public void setIdAutobus(int idAutobus) { this.idAutobus = idAutobus; }

    public int getIdConductor() { return idConductor; }
    public void setIdConductor(int idConductor) { this.idConductor = idConductor; }

    public Timestamp getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(Timestamp fechaSalida) { this.fechaSalida = fechaSalida; }

    public Timestamp getFechaLlegada() { return fechaLlegada; }
    public void setFechaLlegada(Timestamp fechaLlegada) { this.fechaLlegada = fechaLlegada; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Viaje #" + idViaje + " (" + fechaSalida + ")";
    }
}
