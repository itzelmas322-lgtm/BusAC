/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Cindy
 */
public class Ruta {
    
    private int idRuta;
    private String origen;
    private String destino;
    private double distanciaKm;
    private double precio;
    private int duracionMinutos;
    private String estado;

    public Ruta() {
    }

    public Ruta(int idRuta, String origen, String destino, double distanciaKm, double precio, int duracionMinutos, String estado) {
        this.idRuta = idRuta;
        this.origen = origen;
        this.destino = destino;
        this.distanciaKm = distanciaKm;
        this.precio = precio;
        this.duracionMinutos = duracionMinutos;
        this.estado = estado;
    }

    public int getIdRuta() { return idRuta; }
    public void setIdRuta(int idRuta) { this.idRuta = idRuta; }

    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }

    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }

    public double getDistanciaKm() { return distanciaKm; }
    public void setDistanciaKm(double distanciaKm) { this.distanciaKm = distanciaKm; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return origen + " -> " + destino + " ($" + precio + ")";
    }
}
