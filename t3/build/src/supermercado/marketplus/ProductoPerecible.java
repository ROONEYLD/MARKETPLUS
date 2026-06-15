/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package supermercado.marketplus;

/**
 *
 * @author User
 */
public class ProductoPerecible extends Producto {
    private String fechaVencimiento;

    public ProductoPerecible() {
    }

    public ProductoPerecible(String codigo,String nombre,double precio,int stock,String fechaVencimiento) {
        super(codigo, nombre, precio, stock);
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    @Override
    public String mostrarDatos() {

        return "PERECIBLE -> "
                + getCodigo()
                + " | "
                + getNombre()
                + " | Vence: "
                + fechaVencimiento
                + " | Precio: "
                + getPrecio()
                + " | Stock: "
                + getStock();
    }
}
