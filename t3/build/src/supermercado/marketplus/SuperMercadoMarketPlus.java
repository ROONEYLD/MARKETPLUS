/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package supermercado.marketplus;

import java.time.LocalDate;
import java.util.Scanner;
/**
 *
 * @author User
 */
public class SuperMercadoMarketPlus {
    static Scanner sc = new Scanner(System.in);
    static ControladorProducto cp = new ControladorProducto();
    static ControladorCliente cc = new ControladorCliente();
    static ControladorVenta cv = new ControladorVenta();
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        cargarDatosPrueba();

        int opcion;

        do {
            mostrarMenu();
            opcion = leerEntero("Opcion: ");

            if (opcion == 1) {
                registrarProducto();
            } else if (opcion == 2) {
                cp.listarProductos();
            } else if (opcion == 3) {
                buscarProducto();
            } else if (opcion == 4) {
                actualizarStock();
            } else if (opcion == 5) {
                registrarCliente();
            } else if (opcion == 6) {
                cc.listarClientes();
            } else if (opcion == 7) {
                buscarCliente();
            } else if (opcion == 8) {
                modificarCliente();
            } else if (opcion == 9) {
                registrarVenta();
            } else if (opcion == 10) {
                cv.listarVentas();
            } else if (opcion == 11) {
                buscarVenta();
            } else if (opcion == 12) {
                guardarDatos();
            } else if (opcion == 0) {
                guardarDatos();
                System.out.println("Saliendo del sistema...");
            } else {
                System.out.println("Opcion invalida.");
            }

        } while (opcion != 0);
    }

    public static void mostrarMenu() {
        System.out.println("\n===== MARKETPLUS =====");
        System.out.println("1. Registrar producto");
        System.out.println("2. Listar productos");
        System.out.println("3. Buscar producto");
        System.out.println("4. Actualizar stock");
        System.out.println("5. Registrar cliente");
        System.out.println("6. Listar clientes");
        System.out.println("7. Buscar cliente");
        System.out.println("8. Modificar cliente");
        System.out.println("9. Registrar venta");
        System.out.println("10. Listar ventas");
        System.out.println("11. Buscar venta");
        System.out.println("12. Guardar datos");
        System.out.println("0. Salir");
    }

    public static void registrarProducto() {
        System.out.println("1. Abarrote");
        System.out.println("2. Perecible");

        int tipo;

        do {
            tipo = leerEntero("Tipo: ");
            if (tipo != 1 && tipo != 2) {
                System.out.println("Ingrese 1 o 2.");
            }
        } while (tipo != 1 && tipo != 2);

        String codigo = leerTexto("Codigo: ");
        String nombre = leerTexto("Nombre: ");
        double precio = leerPrecio("Precio: ");
        int stock = leerStock("Stock: ");

        Producto producto;

        if (tipo == 1) {
            String marca = leerTexto("Marca: ");
            producto = new ProductoAbarrote(codigo, nombre, precio, stock, marca);
        } else {
            String fecha = leerTexto("Fecha vencimiento: ");
            producto = new ProductoPerecible(codigo, nombre, precio, stock, fecha);
        }

        if (cp.registrarProducto(producto)) {
            System.out.println("Producto registrado.");
        } else {
            System.out.println("Codigo repetido.");
        }
    }

    public static void buscarProducto() {
        String codigo = leerTexto("Codigo: ");
        Producto p = cp.buscarProducto(codigo);

        if (p != null) {
            System.out.println(p.mostrarDatos());
        } else {
            System.out.println("Producto no encontrado.");
        }
    }

    public static void actualizarStock() {
        String codigo = leerTexto("Codigo: ");
        int stock = leerStock("Nuevo stock: ");

        if (cp.actualizarStock(codigo, stock)) {
            System.out.println("Stock actualizado.");
        } else {
            System.out.println("Producto no encontrado.");
        }
    }

    public static void registrarCliente() {
        String dni = leerDni("DNI: ");
        String nombres = leerTexto("Nombres: ");
        String telefono = leerTelefono("Telefono: ");
        String correo = leerTexto("Correo: ");

        Cliente c = new Cliente();
        c.setDni(dni);
        c.setNombres(nombres);
        c.setTelefono(telefono);
        c.setCorreo(correo);

        if (cc.registrarCliente(c)) {
            System.out.println("Cliente registrado.");
        } else {
            System.out.println("DNI repetido.");
        }
    }

    public static void buscarCliente() {
        String dni = leerDni("DNI: ");
        Cliente c = cc.buscarCliente(dni);

        if (c != null) {
            System.out.println(c.mostrarDatos());
        } else {
            System.out.println("Cliente no encontrado.");
        }
    }

    public static void modificarCliente() {
        String dni = leerDni("DNI a modificar: ");

        if (cc.buscarCliente(dni) == null) {
            System.out.println("Cliente no encontrado.");
            return;
        }

        String nombres = leerTexto("Nuevos nombres: ");
        String telefono = leerTelefono("Nuevo telefono: ");
        String correo = leerTexto("Nuevo correo: ");

        cc.modificarCliente(dni, nombres, telefono, correo);
        System.out.println("Cliente modificado.");
    }

    public static void registrarVenta() {
        String dni = leerDni("DNI cliente: ");
        Cliente cliente = cc.buscarCliente(dni);

        if (cliente == null) {
            System.out.println("Cliente no encontrado.");
            return;
        }

        Venta venta = new Venta("V" + (cv.getVentas().size() + 1), cliente, LocalDate.now().toString());

        String seguir;

        do {
            String codigo = leerTexto("Codigo producto: ");
            Producto producto = cp.buscarProducto(codigo);

            if (producto == null) {
                System.out.println("Producto no encontrado.");
            } else {
                int cantidad = leerCantidad("Cantidad: ");

                if (producto.getStock() >= cantidad) {
                    venta.agregarDetalle(new DetalleVenta(producto, cantidad));
                    cp.descontarStock(codigo, cantidad);
                    System.out.println("Producto agregado.");
                } else {
                    System.out.println("Stock insuficiente.");
                }
            }

            seguir = leerTexto("Agregar otro producto? S/N: ");

            while (!seguir.equalsIgnoreCase("S") && !seguir.equalsIgnoreCase("N")) {
                System.out.println("Ingrese S o N.");
                seguir = leerTexto("Agregar otro producto? S/N: ");
            }

        } while (seguir.equalsIgnoreCase("S"));

        if (cv.registrarVenta(venta)) {
            System.out.println("Venta registrada.");
            System.out.println(venta.mostrarDatos());
        } else {
            System.out.println("No se registro venta vacia.");
        }
    }

    public static void buscarVenta() {
        String codigo = leerTexto("Codigo venta: ");
        Venta v = cv.buscarVenta(codigo);

        if (v != null) {
            System.out.println(v.mostrarDatos());
        } else {
            System.out.println("Venta no encontrada.");
        }
    }

    public static void guardarDatos() {
        String productos = "";

        for (Producto p : cp.getProductos()) {
            productos += p.mostrarDatos() + "\n";
        }

        String clientes = "";

        for (Cliente c : cc.getClientes()) {
            clientes += c.mostrarDatos() + "\n";
        }

        String ventas = "";

        for (Venta v : cv.getVentas()) {
            ventas += v.mostrarDatos() + "\n----------------\n";
        }

        ArchivoUtil.guardarTexto("productos.txt", productos);
        ArchivoUtil.guardarTexto("clientes.txt", clientes);
        ArchivoUtil.guardarTexto("ventas.txt", ventas);
    }

    public static int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Ingrese un numero entero.");
            }
        }
    }

    public static double leerDouble(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Double.parseDouble(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Ingrese un numero valido.");
            }
        }
    }

    public static String leerTexto(String mensaje) {
        String texto;

        do {
            System.out.print(mensaje);
            texto = sc.nextLine();

            if (texto.trim().isEmpty()) {
                System.out.println("No puede estar vacio.");
            }
        } while (texto.trim().isEmpty());

        return texto;
    }

    public static String leerDni(String mensaje) {
        String dni;

        do {
            System.out.print(mensaje);
            dni = sc.nextLine();

            if (!dni.matches("\\d{8}")) {
                System.out.println("DNI debe tener 8 digitos.");
            }
        } while (!dni.matches("\\d{8}"));

        return dni;
    }

    public static String leerTelefono(String mensaje) {
        String telefono;

        do {
            System.out.print(mensaje);
            telefono = sc.nextLine();

            if (!telefono.matches("\\d{9}")) {
                System.out.println("Telefono debe tener 9 digitos.");
            }
        } while (!telefono.matches("\\d{9}"));

        return telefono;
    }

    public static double leerPrecio(String mensaje) {
        double precio;

        do {
            precio = leerDouble(mensaje);

            if (precio <= 0) {
                System.out.println("Precio debe ser mayor a 0.");
            }
        } while (precio <= 0);

        return precio;
    }

    public static int leerStock(String mensaje) {
        int stock;

        do {
            stock = leerEntero(mensaje);

            if (stock < 0) {
                System.out.println("Stock no puede ser negativo.");
            }
        } while (stock < 0);

        return stock;
    }

    public static int leerCantidad(String mensaje) {
        int cantidad;

        do {
            cantidad = leerEntero(mensaje);

            if (cantidad <= 0) {
                System.out.println("Cantidad debe ser mayor a 0.");
            }
        } while (cantidad <= 0);

        return cantidad;
    }

    public static void cargarDatosPrueba() {
        cp.registrarProducto(new ProductoAbarrote("P001", "Arroz", 4.50, 20, "Costeno"));
        cp.registrarProducto(new ProductoPerecible("P002", "Leche", 4.20, 15, "2026-12-30"));

        Cliente c = new Cliente();
        c.setDni("12345678");
        c.setNombres("Juan Perez");
        c.setTelefono("987654321");
        c.setCorreo("juan@gmail.com");

        cc.registrarCliente(c);
    }
}
