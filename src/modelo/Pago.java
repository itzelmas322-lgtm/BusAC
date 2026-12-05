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
public class Pago {
    private int idPago;
    private int idVenta;
    private Timestamp fecha;
    private double monto;
    private String metodo;
    private String referencia;
    private double recibido;
    private double cambio;

    public Pago() {
    }

    public Pago(int idPago, int idVenta, Timestamp fecha, double monto, String metodo, String referencia, double recibido, double cambio) {
        this.idPago = idPago;
        this.idVenta = idVenta;
        this.fecha = fecha;
        this.monto = monto;
        this.metodo = metodo;
        this.referencia = referencia;
        this.recibido = recibido;
        this.cambio = cambio;
    }

    public int getIdPago() { return idPago; }
    public void setIdPago(int idPago) { this.idPago = idPago; }

    public int getIdVenta() { return idVenta; }
    public void setIdVenta(int idVenta) { this.idVenta = idVenta; }

    public Timestamp getFecha() { return fecha; }
    public void setFecha(Timestamp fecha) { this.fecha = fecha; }

    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }

    public String getMetodo() { return metodo; }
    public void setMetodo(String metodo) { this.metodo = metodo; }

    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }

    public double getRecibido() { return recibido; }
    public void setRecibido(double recibido) { this.recibido = recibido; }

    public double getCambio() { return cambio; }
    public void setCambio(double cambio) { this.cambio = cambio; }

}
