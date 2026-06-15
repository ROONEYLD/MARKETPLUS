/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package supermercado.marketplus;

/**
 *
 * @author User
 */
public class ProductoAbarrote extends Producto {
    private String marca;

    public ProductoAbarrote() {
    }

    public ProductoAbarrote(String codigo,String nombre, double precio,int stock,String marca) {
        super(codigo, nombre, precio, stock);
        this.marca = marca;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    @Override
    public String mostrarDatos() {
        return "ABARROTE | Codigo: " + codigo + " | Nombre: " + nombre
                + " | Precio: S/ " + precio + " | Stock: " + stock
                + " | Marca: " + marca;
    }
}
