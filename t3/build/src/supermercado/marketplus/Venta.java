/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package supermercado.marketplus;

import java.util.ArrayList;

/**
 *
 * @author User
 */
public class Venta {
    private String codigoVenta;
    private Cliente cliente;
    private String fecha;
    private ArrayList<DetalleVenta> detalles;

    public Venta(String codigoVenta, Cliente cliente, String fecha) {
        this.codigoVenta = codigoVenta;
        this.cliente = cliente;
        this.fecha = fecha;
        this.detalles = new ArrayList<>();
    }

    public String getCodigoVenta() {
        return codigoVenta;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public String getFecha() {
        return fecha;
    }

    public ArrayList<DetalleVenta> getDetalles() {
        return detalles;
    }

    public void agregarDetalle(DetalleVenta detalle) {
        detalles.add(detalle);
    }

    public double calcularTotal() {
        double total = 0;

        for (DetalleVenta d : detalles) {
            total += d.calcularSubtotal();
        }

        return total;
    }

    public String mostrarDatos() {
        String texto = "Venta: " + codigoVenta + "\n";
        texto += "Fecha: " + fecha + "\n";
        texto += "Cliente: " + cliente.getNombres() + "\n";

        for (DetalleVenta d : detalles) {
            texto += d.mostrarDetalle() + "\n";
        }

        texto += "TOTAL: S/ " + calcularTotal();
        return texto;
    }
}
