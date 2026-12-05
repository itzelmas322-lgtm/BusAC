/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author Cindy
 */
public class Asiento {
    private int idAsiento;
    private int idAutobus;
    private int numero;

    public Asiento() {
    }

    public Asiento(int idAsiento, int idAutobus, int numero) {
        this.idAsiento = idAsiento;
        this.idAutobus = idAutobus;
        this.numero = numero;
    }

    public int getIdAsiento() { return idAsiento; }
    public void setIdAsiento(int idAsiento) { this.idAsiento = idAsiento; }

    public int getIdAutobus() { return idAutobus; }
    public void setIdAutobus(int idAutobus) { this.idAutobus = idAutobus; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    @Override
    public String toString() {
        return "Asiento " + numero;
    }
}
