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
public class ControladorCliente {
    private ArrayList<Cliente> clientes = new ArrayList<>();

    public ArrayList<Cliente> getClientes() {
        return clientes;
    }

    // Registra cliente evitando DNI repetido
    public boolean registrarCliente(Cliente cliente) {
        if (buscarCliente(cliente.getDni()) == null) {
            clientes.add(cliente);
            return true;
        }
        return false;
    }

    // Busca cliente por DNI
    public Cliente buscarCliente(String dni) {
        for (Cliente c : clientes) {
            if (c.getDni().equals(dni)) {
                return c;
            }
        }
        return null;
    }

    // Modifica datos del cliente
    public boolean modificarCliente(String dni, String nombres, String telefono, String correo) {
        Cliente c = buscarCliente(dni);

        if (c != null) {
            c.setNombres(nombres);
            c.setTelefono(telefono);
            c.setCorreo(correo);
            return true;
        }

        return false;
    }

    public void listarClientes() {
        if (clientes.isEmpty()) {
            System.out.println("No hay clientes registrados.");
        } else {
            for (Cliente c : clientes) {
                System.out.println(c.mostrarDatos());
            }
        }
    }
}
