/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package supermercado.marketplus;

/**
 *
 * @author User
 */
public abstract class Persona {
    protected String dni;
    protected String nombres;
    protected String telefono;

    public Persona() {
    }

    public Persona(String dni, String nombres, String telefono) {
        this.dni = dni;
        this.nombres = nombres;
        this.telefono = telefono;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        if (dni != null && dni.matches("\\d{8}")) {
            this.dni = dni;
        } else {
            System.out.println("Error: DNI invalido.");
        }
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        if (nombres != null && !nombres.trim().isEmpty()) {
            this.nombres = nombres;
        } else {
            System.out.println("Error: nombres vacios.");
        }
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono != null && telefono.matches("\\d{9}")) {
            this.telefono = telefono;
        } else {
            System.out.println("Error: telefono invalido.");
        }
    }

    public abstract String mostrarDatos();
}
