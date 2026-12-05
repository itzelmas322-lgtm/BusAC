/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Cindy
 */
public class Conductor {
   private int idConductor;
    private String nombre;
    private String licencia;
    private String telefono;
    private String estado;

    public Conductor() {
    }

    public Conductor(int idConductor, String nombre, String licencia, String telefono, String estado) {
        this.idConductor = idConductor;
        this.nombre = nombre;
        this.licencia = licencia;
        this.telefono = telefono;
        this.estado = estado;
    }

    public int getIdConductor() { return idConductor; }
    public void setIdConductor(int idConductor) { this.idConductor = idConductor; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getLicencia() { return licencia; }
    public void setLicencia(String licencia) { this.licencia = licencia; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return nombre;
    } 
}
