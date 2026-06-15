/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package supermercado.marketplus;

/**
 *
 * @author User
 */
public class Cliente extends Persona {
    private String correo;

    public Cliente() {
    }

    public Cliente(String dni, String nombres,
            String telefono, String correo) {

        super(dni, nombres, telefono);
        this.correo = correo;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if (correo != null && !correo.trim().isEmpty()) {
            this.correo = correo;
        } else {
            this.correo = "Sin correo";
        }
    }
    @Override
    public String mostrarDatos() {
        return "DNI: " + dni + " | Nombres: " + nombres
                + " | Telefono: " + telefono + " | Correo: " + correo;
    }
}
