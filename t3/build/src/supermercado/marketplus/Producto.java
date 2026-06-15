/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package supermercado.marketplus;

/**
 *
 * @author User
 */
public abstract class Producto {
    protected String codigo;
    protected String nombre;
    protected double precio;
    protected int stock;
    public Producto() {
    }

    public Producto(String codigo,String nombre,double precio,int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo != null && !codigo.trim().isEmpty()) {
            this.codigo = codigo;
        } else {
            System.out.println("Error: codigo vacio.");
        }
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre != null && !nombre.trim().isEmpty()) {
            this.nombre = nombre;
        } else {
        System.out.println("Error: el nombre no puede estar vacio.");
        }
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
       if (precio > 0) {
            this.precio = precio;
        } else {
        System.out.println("Error: el precio debe ser mayor que cero.");
        }
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
       if (stock >= 0) {
             this.stock = stock;
        } else {
        System.out.println("Error: stock invalido.");
        }
    }
    public abstract String mostrarDatos();
    
}
