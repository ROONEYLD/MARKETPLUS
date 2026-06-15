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
public class ControladorProducto {
    private ArrayList<Producto> productos = new ArrayList<>();

    public ArrayList<Producto> getProductos() {
        return productos;
    }

    // Registra producto evitando codigos repetidos
    public boolean registrarProducto(Producto producto) {
        if (buscarProducto(producto.getCodigo()) == null) {
            productos.add(producto);
            return true;
        }
        return false;
    }

    // Busca producto por codigo
    public Producto buscarProducto(String codigo) {
        for (Producto p : productos) {
            if (p.getCodigo().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }

    // Actualiza el stock de un producto
    public boolean actualizarStock(String codigo, int stock) {
        Producto p = buscarProducto(codigo);

        if (p != null && stock >= 0) {
            p.setStock(stock);
            return true;
        }

        return false;
    }

    // Descuenta stock al vender
    public boolean descontarStock(String codigo, int cantidad) {
        Producto p = buscarProducto(codigo);

        if (p != null && cantidad > 0 && p.getStock() >= cantidad) {
            p.setStock(p.getStock() - cantidad);
            return true;
        }

        return false;
    }

    public void listarProductos() {
        if (productos.isEmpty()) {
            System.out.println("No hay productos registrados.");
        } else {
            for (Producto p : productos) {
                System.out.println(p.mostrarDatos());
            }
        }
    }

    public void mostrarStockBajo(int limite) {
        for (Producto p : productos) {
            if (p.getStock() <= limite) {
                System.out.println(p.mostrarDatos());
            }
        }
    }
}
