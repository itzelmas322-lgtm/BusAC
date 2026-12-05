/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Cindy
 */
public class Boleto {
    private int idBoleto;
    private int idVenta;
    private int idPasajero;
    private int idViaje;
    private int idAutobus;
    private int idAsiento;
    private double precio;
    private String estado;
    private Integer asientoActivo;

    public Boleto() {
    }

    public Boleto(int idBoleto, int idVenta, int idPasajero, int idViaje, int idAutobus, int idAsiento, double precio, String estado, Integer asientoActivo) {
        this.idBoleto = idBoleto;
        this.idVenta = idVenta;
        this.idPasajero = idPasajero;
        this.idViaje = idViaje;
        this.idAutobus = idAutobus;
        this.idAsiento = idAsiento;
        this.precio = precio;
        this.estado = estado;
        this.asientoActivo = asientoActivo;
    }

    public int getIdBoleto() { return idBoleto; }
    public void setIdBoleto(int idBoleto) { this.idBoleto = idBoleto; }

    public int getIdVenta() { return idVenta; }
    public void setIdVenta(int idVenta) { this.idVenta = idVenta; }

    public int getIdPasajero() { return idPasajero; }
    public void setIdPasajero(int idPasajero) { this.idPasajero = idPasajero; }

    public int getIdViaje() { return idViaje; }
    public void setIdViaje(int idViaje) { this.idViaje = idViaje; }

    public int getIdAutobus() { return idAutobus; }
    public void setIdAutobus(int idAutobus) { this.idAutobus = idAutobus; }

    public int getIdAsiento() { return idAsiento; }
    public void setIdAsiento(int idAsiento) { this.idAsiento = idAsiento; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Integer getAsientoActivo() { return asientoActivo; }
    public void setAsientoActivo(Integer asientoActivo) { this.asientoActivo = asientoActivo; }
}

