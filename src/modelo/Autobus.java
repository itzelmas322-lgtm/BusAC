/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Cindy
 */
public class Autobus {
    private int idAutobus;
    private String numeroEconomico;
    private String placas;
    private String modelo;
    private int capacidad;
    private String estado;

    public Autobus() {
    }

    public Autobus(int idAutobus, String numeroEconomico, String placas, String modelo, int capacidad, String estado) {
        this.idAutobus = idAutobus;
        this.numeroEconomico = numeroEconomico;
        this.placas = placas;
        this.modelo = modelo;
        this.capacidad = capacidad;
        this.estado = estado;
    }

    public int getIdAutobus() { return idAutobus; }
    public void setIdAutobus(int idAutobus) { this.idAutobus = idAutobus; }

    public String getNumeroEconomico() { return numeroEconomico; }
    public void setNumeroEconomico(String numeroEconomico) { this.numeroEconomico = numeroEconomico; }

    public String getPlacas() { return placas; }
    public void setPlacas(String placas) { this.placas = placas; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return numeroEconomico + " (" + capacidad + " asientos)";
    }
    
}
