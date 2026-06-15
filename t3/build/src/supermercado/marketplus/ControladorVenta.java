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
public class ControladorVenta {
    private ArrayList<Venta> ventas = new ArrayList<>();

    public ArrayList<Venta> getVentas() {
        return ventas;
    }
    // Registra venta solo si tiene productos
    public boolean registrarVenta(Venta venta) {
        if (venta != null && !venta.getDetalles().isEmpty()) {
            ventas.add(venta);
            return true;
        }
        return false;
    }
    // Busca venta por codigo
    public Venta buscarVenta(String codigo) {
        for (Venta v : ventas) {
            if (v.getCodigoVenta().equalsIgnoreCase(codigo)) {
                return v;
            }
        }
        return null;
    }
    public void listarVentas() {
        if (ventas.isEmpty()) {
            System.out.println("No hay ventas registradas.");
        } else {
            for (Venta v : ventas) {
                System.out.println(v.mostrarDatos());
                System.out.println("--------------------------");
            }
        }
    }
}
