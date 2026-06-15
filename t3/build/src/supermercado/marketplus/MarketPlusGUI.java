package supermercado.marketplus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Interfaz grafica principal de MarketPlus.
 * Agrega este archivo al paquete supermercado.marketplus y ejecuta main().
 */
public class MarketPlusGUI extends JFrame {

    // ── Controladores ──────────────────────────────────────────────────────────
    private final ControladorProducto cp = new ControladorProducto();
    private final ControladorCliente  cc = new ControladorCliente();
    private final ControladorVenta    cv = new ControladorVenta();

    // ── Paleta de colores ──────────────────────────────────────────────────────
    private static final Color COLOR_PRIMARIO   = new Color(0x1B6CA8);
    private static final Color COLOR_ACENTO     = new Color(0x27AE60);
    private static final Color COLOR_FONDO      = new Color(0xF5F6FA);
    private static final Color COLOR_PANEL      = Color.WHITE;
    private static final Color COLOR_TEXTO      = new Color(0x2C3E50);
    private static final Color COLOR_SUBTEXTO   = new Color(0x7F8C8D);
    private static final Color COLOR_PELIGRO    = new Color(0xC0392B);
    private static final Color COLOR_BORDE      = new Color(0xDDE1E7);

    // ── Fuentes ────────────────────────────────────────────────────────────────
    private static final Font FUENTE_TITULO  = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FUENTE_NORMAL  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FUENTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FUENTE_GRANDE  = new Font("Segoe UI", Font.BOLD,  22);

    // ── Venta en curso ─────────────────────────────────────────────────────────
    private Venta ventaActual = null;
    private DefaultTableModel modeloCarrito;

    // ── Modelos de tablas ──────────────────────────────────────────────────────
    private DefaultTableModel modeloProductos;
    private DefaultTableModel modeloClientes;
    private DefaultTableModel modeloVentas;

    // ── Métricas del dashboard ─────────────────────────────────────────────────
    private JLabel lblTotalProductos, lblTotalClientes, lblTotalVentas, lblTotalIngresos;
    private DefaultTableModel modeloStockBajo, modeloUltimasVentas;

    // ──────────────────────────────────────────────────────────────────────────
    public MarketPlusGUI() {
        setTitle("MarketPlus — Sistema de Supermercado");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 660);
        setLocationRelativeTo(null);
        setBackground(COLOR_FONDO);
        cargarDatosPrueba();
        initUI();
        setVisible(true);
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  CONSTRUCCION DE LA UI
    // ──────────────────────────────────────────────────────────────────────────
    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(COLOR_FONDO);

        root.add(crearTopBar(), BorderLayout.NORTH);
        root.add(crearCuerpo(),  BorderLayout.CENTER);

        setContentPane(root);
    }

    // ── Barra superior ─────────────────────────────────────────────────────────
    private JPanel crearTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(COLOR_PRIMARIO);
        bar.setPreferredSize(new Dimension(0, 52));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));

        JLabel logo = new JLabel("🛒  MarketPlus");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        logo.setForeground(Color.WHITE);
        bar.add(logo, BorderLayout.WEST);

        return bar;
    }

    // ── Cuerpo principal con JTabbedPane ───────────────────────────────────────
    private JTabbedPane crearCuerpo() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FUENTE_NORMAL);
        tabs.setBackground(COLOR_FONDO);

        tabs.addTab("📊  Dashboard",  panelDashboard());
        tabs.addTab("📦  Productos",  panelProductos());
        tabs.addTab("👥  Clientes",   panelClientes());
        tabs.addTab("🧾  Ventas",     panelVentas());

        // Actualiza el dashboard al cambiar de pestaña
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedIndex() == 0) actualizarDashboard();
        });

        return tabs;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL DASHBOARD
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel panelDashboard() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.setBackground(COLOR_FONDO);

        // Fila de métricas
        JPanel filaMetricas = new JPanel(new GridLayout(1, 4, 12, 0));
        filaMetricas.setOpaque(false);
        lblTotalProductos = crearMetrica(filaMetricas, "Productos",  "0", COLOR_PRIMARIO);
        lblTotalClientes  = crearMetrica(filaMetricas, "Clientes",   "0", COLOR_ACENTO);
        lblTotalVentas    = crearMetrica(filaMetricas, "Ventas",     "0", new Color(0x8E44AD));
        lblTotalIngresos  = crearMetrica(filaMetricas, "Ingresos (S/)", "0.00", new Color(0xE67E22));
        p.add(filaMetricas, BorderLayout.NORTH);

        // Tablas inferiores
        JPanel filaTabs = new JPanel(new GridLayout(1, 2, 12, 0));
        filaTabs.setOpaque(false);

        modeloStockBajo = crearModelo(new String[]{"Código", "Nombre", "Stock", "Precio"});
        filaTabs.add(crearCardTabla("⚠  Stock bajo (≤ 5)", modeloStockBajo));

        modeloUltimasVentas = crearModelo(new String[]{"Código", "Cliente", "Fecha", "Total"});
        filaTabs.add(crearCardTabla("🕐  Últimas ventas", modeloUltimasVentas));

        p.add(filaTabs, BorderLayout.CENTER);

        actualizarDashboard();
        return p;
    }

    private JLabel crearMetrica(JPanel parent, String etiqueta, String valor, Color color) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(COLOR_PANEL);
        card.setBorder(new CompoundBorder(
            new LineBorder(COLOR_BORDE, 1, true),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(FUENTE_PEQUENA);
        lbl.setForeground(COLOR_SUBTEXTO);

        JLabel val = new JLabel(valor);
        val.setFont(FUENTE_GRANDE);
        val.setForeground(color);

        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        parent.add(card);
        return val;
    }

    private void actualizarDashboard() {
        lblTotalProductos.setText(String.valueOf(cp.getProductos().size()));
        lblTotalClientes.setText(String.valueOf(cc.getClientes().size()));
        lblTotalVentas.setText(String.valueOf(cv.getVentas().size()));
        double ingresos = 0;
        for (Venta v : cv.getVentas()) ingresos += v.calcularTotal();
        lblTotalIngresos.setText(String.format("%.2f", ingresos));

        modeloStockBajo.setRowCount(0);
        for (Producto prod : cp.getProductos()) {
            if (prod.getStock() <= 5)
                modeloStockBajo.addRow(new Object[]{
                    prod.getCodigo(), prod.getNombre(), prod.getStock(),
                    String.format("S/ %.2f", prod.getPrecio())
                });
        }

        modeloUltimasVentas.setRowCount(0);
        ArrayList<Venta> ventas = cv.getVentas();
        int inicio = Math.max(0, ventas.size() - 5);
        for (int i = ventas.size() - 1; i >= inicio; i--) {
            Venta v = ventas.get(i);
            modeloUltimasVentas.addRow(new Object[]{
                v.getCodigoVenta(), v.getCliente().getNombres(),
                v.getFecha(), String.format("S/ %.2f", v.calcularTotal())
            });
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL PRODUCTOS
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel panelProductos() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.setBackground(COLOR_FONDO);

        // ── Formulario ──
        JPanel form = crearCard("Registrar producto");
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Abarrote", "Perecible"});
        JTextField tfCodigo = campo();
        JTextField tfNombre = campo();
        JTextField tfPrecio = campo();
        JTextField tfStock  = campo();
        JTextField tfExtra  = campo();
        JLabel    lblExtra  = etiqueta("Marca:");

        // Tipo
        g.gridx = 0; g.gridy = 0; form.add(etiqueta("Tipo:"), g);
        g.gridx = 1; form.add(cbTipo, g);
        // Código
        g.gridx = 2; form.add(etiqueta("Código:"), g);
        g.gridx = 3; form.add(tfCodigo, g);
        // Nombre
        g.gridx = 0; g.gridy = 1; form.add(etiqueta("Nombre:"), g);
        g.gridx = 1; form.add(tfNombre, g);
        // Precio
        g.gridx = 2; form.add(etiqueta("Precio (S/):"), g);
        g.gridx = 3; form.add(tfPrecio, g);
        // Stock
        g.gridx = 0; g.gridy = 2; form.add(etiqueta("Stock:"), g);
        g.gridx = 1; form.add(tfStock, g);
        // Extra (Marca / Fecha venc.)
        g.gridx = 2; form.add(lblExtra, g);
        g.gridx = 3; form.add(tfExtra, g);

        cbTipo.addActionListener(e -> lblExtra.setText(
            cbTipo.getSelectedIndex() == 0 ? "Marca:" : "Fecha venc. (YYYY-MM-DD):"
        ));

        // Botón registrar
        JButton btnReg = boton("Registrar", COLOR_ACENTO);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 4; g.anchor = GridBagConstraints.WEST;
        form.add(btnReg, g);

        p.add(form, BorderLayout.NORTH);

        // ── Tabla ──
        modeloProductos = crearModelo(new String[]{"Código","Nombre","Tipo","Precio","Stock","Extra"});
        JPanel cardTabla = crearCardTabla("Lista de productos", modeloProductos);

        // Buscar
        JTextField tfBuscar = new JTextField(20);
        tfBuscar.setFont(FUENTE_NORMAL);
        tfBuscar.putClientProperty("JTextField.placeholderText", "Buscar por código o nombre…");
        JButton btnBuscar = boton("Buscar", COLOR_PRIMARIO);
        JButton btnStockAct = boton("Actualizar stock", new Color(0xE67E22));
        JButton btnEliminar = boton("Eliminar", COLOR_PELIGRO);

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barra.setOpaque(false);
        barra.add(new JLabel("Buscar:")); barra.add(tfBuscar);
        barra.add(btnBuscar); barra.add(btnStockAct); barra.add(btnEliminar);
        cardTabla.add(barra, BorderLayout.NORTH);

        p.add(cardTabla, BorderLayout.CENTER);

        refrescarTablaProductos();

        // ── Acciones ──
        btnReg.addActionListener(e -> {
            String cod   = tfCodigo.getText().trim();
            String nom   = tfNombre.getText().trim();
            String extra = tfExtra.getText().trim();
            double precio; int stock;
            try { precio = Double.parseDouble(tfPrecio.getText().trim()); }
            catch (NumberFormatException ex) { error("Precio inválido."); return; }
            try { stock = Integer.parseInt(tfStock.getText().trim()); }
            catch (NumberFormatException ex) { error("Stock inválido."); return; }
            if (cod.isEmpty() || nom.isEmpty() || extra.isEmpty()) { error("Completa todos los campos."); return; }
            if (precio <= 0) { error("El precio debe ser mayor a 0."); return; }
            if (stock < 0)   { error("El stock no puede ser negativo."); return; }
            Producto prod;
            if (cbTipo.getSelectedIndex() == 0)
                prod = new ProductoAbarrote(cod, nom, precio, stock, extra);
            else
                prod = new ProductoPerecible(cod, nom, precio, stock, extra);
            if (cp.registrarProducto(prod)) {
                info("Producto registrado correctamente.");
                tfCodigo.setText(""); tfNombre.setText(""); tfPrecio.setText("");
                tfStock.setText(""); tfExtra.setText("");
                refrescarTablaProductos();
            } else {
                error("El código ya existe.");
            }
        });

        btnBuscar.addActionListener(e -> {
            String q = tfBuscar.getText().trim().toLowerCase();
            modeloProductos.setRowCount(0);
            for (Producto prod : cp.getProductos()) {
                if (prod.getCodigo().toLowerCase().contains(q) || prod.getNombre().toLowerCase().contains(q))
                    modeloProductos.addRow(filaProducto(prod));
            }
        });

        btnStockAct.addActionListener(e -> {
            JTable tabla = obtenerTabla(cardTabla);
            int fila = tabla.getSelectedRow();
            if (fila < 0) { error("Selecciona un producto."); return; }
            String cod = (String) modeloProductos.getValueAt(fila, 0);
            String ns = JOptionPane.showInputDialog(this, "Nuevo stock para " + cod + ":");
            if (ns == null) return;
            try {
                int nv = Integer.parseInt(ns.trim());
                if (cp.actualizarStock(cod, nv)) { info("Stock actualizado."); refrescarTablaProductos(); }
                else error("No se pudo actualizar.");
            } catch (NumberFormatException ex) { error("Ingresa un número válido."); }
        });

        btnEliminar.addActionListener(e -> {
            JTable tabla = obtenerTabla(cardTabla);
            int fila = tabla.getSelectedRow();
            if (fila < 0) { error("Selecciona un producto."); return; }
            String cod = (String) modeloProductos.getValueAt(fila, 0);
            int conf = JOptionPane.showConfirmDialog(this, "¿Eliminar producto " + cod + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (conf == JOptionPane.YES_OPTION) {
                cp.getProductos().removeIf(pr -> pr.getCodigo().equalsIgnoreCase(cod));
                info("Producto eliminado.");
                refrescarTablaProductos();
            }
        });

        return p;
    }

    private Object[] filaProducto(Producto pr) {
        String extra = pr instanceof ProductoAbarrote
            ? ((ProductoAbarrote) pr).getMarca()
            : ((ProductoPerecible) pr).getFechaVencimiento();
        return new Object[]{pr.getCodigo(), pr.getNombre(),
            pr instanceof ProductoAbarrote ? "Abarrote" : "Perecible",
            String.format("S/ %.2f", pr.getPrecio()), pr.getStock(), extra};
    }

    private void refrescarTablaProductos() {
        modeloProductos.setRowCount(0);
        for (Producto pr : cp.getProductos()) modeloProductos.addRow(filaProducto(pr));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL CLIENTES
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel panelClientes() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.setBackground(COLOR_FONDO);

        JPanel form = crearCard("Registrar / Modificar cliente");
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        JTextField tfDni      = campo();
        JTextField tfNombres  = campo();
        JTextField tfTelefono = campo();
        JTextField tfCorreo   = campo();

        g.gridx = 0; g.gridy = 0; form.add(etiqueta("DNI (8 dígitos):"), g);
        g.gridx = 1; form.add(tfDni, g);
        g.gridx = 2; form.add(etiqueta("Nombres:"), g);
        g.gridx = 3; form.add(tfNombres, g);

        g.gridx = 0; g.gridy = 1; form.add(etiqueta("Teléfono (9 dígitos):"), g);
        g.gridx = 1; form.add(tfTelefono, g);
        g.gridx = 2; form.add(etiqueta("Correo:"), g);
        g.gridx = 3; form.add(tfCorreo, g);

        JButton btnReg  = boton("Registrar",  COLOR_ACENTO);
        JButton btnMod  = boton("Modificar",  COLOR_PRIMARIO);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(btnReg); btnPanel.add(btnMod);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 4; g.anchor = GridBagConstraints.WEST;
        form.add(btnPanel, g);

        p.add(form, BorderLayout.NORTH);

        modeloClientes = crearModelo(new String[]{"DNI","Nombres","Teléfono","Correo"});
        JPanel cardTabla = crearCardTabla("Lista de clientes", modeloClientes);

        JTextField tfBuscar = new JTextField(20);
        JButton btnBuscar = boton("Buscar", COLOR_PRIMARIO);
        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barra.setOpaque(false);
        barra.add(new JLabel("Buscar:")); barra.add(tfBuscar); barra.add(btnBuscar);
        cardTabla.add(barra, BorderLayout.NORTH);

        p.add(cardTabla, BorderLayout.CENTER);
        refrescarTablaClientes();

        // Doble click para cargar datos en el form
        JTable tabla = obtenerTabla(cardTabla);
        tabla.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    int fila = tabla.getSelectedRow();
                    tfDni.setText((String) modeloClientes.getValueAt(fila, 0));
                    tfNombres.setText((String) modeloClientes.getValueAt(fila, 1));
                    tfTelefono.setText((String) modeloClientes.getValueAt(fila, 2));
                    tfCorreo.setText((String) modeloClientes.getValueAt(fila, 3));
                }
            }
        });

        btnReg.addActionListener(e -> {
            String dni  = tfDni.getText().trim();
            String nom  = tfNombres.getText().trim();
            String tel  = tfTelefono.getText().trim();
            String cor  = tfCorreo.getText().trim();
            if (!dni.matches("\\d{8}"))  { error("DNI debe tener 8 dígitos."); return; }
            if (nom.isEmpty())           { error("El nombre no puede estar vacío."); return; }
            if (!tel.matches("\\d{9}"))  { error("Teléfono debe tener 9 dígitos."); return; }
            Cliente c = new Cliente();
            c.setDni(dni); c.setNombres(nom); c.setTelefono(tel); c.setCorreo(cor);
            if (cc.registrarCliente(c)) {
                info("Cliente registrado.");
                tfDni.setText(""); tfNombres.setText(""); tfTelefono.setText(""); tfCorreo.setText("");
                refrescarTablaClientes();
            } else error("El DNI ya está registrado.");
        });

        btnMod.addActionListener(e -> {
            String dni = tfDni.getText().trim();
            String nom = tfNombres.getText().trim();
            String tel = tfTelefono.getText().trim();
            String cor = tfCorreo.getText().trim();
            if (!dni.matches("\\d{8}")) { error("DNI debe tener 8 dígitos."); return; }
            if (cc.modificarCliente(dni, nom, tel, cor)) {
                info("Cliente modificado.");
                refrescarTablaClientes();
            } else error("Cliente no encontrado.");
        });

        btnBuscar.addActionListener(e -> {
            String q = tfBuscar.getText().trim().toLowerCase();
            modeloClientes.setRowCount(0);
            for (Cliente c : cc.getClientes()) {
                if (c.getDni().contains(q) || c.getNombres().toLowerCase().contains(q))
                    modeloClientes.addRow(new Object[]{c.getDni(), c.getNombres(), c.getTelefono(), c.getCorreo()});
            }
        });

        return p;
    }

    private void refrescarTablaClientes() {
        modeloClientes.setRowCount(0);
        for (Cliente c : cc.getClientes())
            modeloClientes.addRow(new Object[]{c.getDni(), c.getNombres(), c.getTelefono(), c.getCorreo()});
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  PANEL VENTAS
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel panelVentas() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.setBackground(COLOR_FONDO);

        // ── Formulario nueva venta ──
        JPanel form = crearCard("Nueva venta");
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = gbc();

        JTextField tfDni  = campo();
        JTextField tfProd = campo();
        JTextField tfCant = campo();
        tfCant.setText("1");

        g.gridx = 0; g.gridy = 0; form.add(etiqueta("DNI cliente:"), g);
        g.gridx = 1; form.add(tfDni, g);
        g.gridx = 2; form.add(etiqueta("Código producto:"), g);
        g.gridx = 3; form.add(tfProd, g);
        g.gridx = 0; g.gridy = 1; form.add(etiqueta("Cantidad:"), g);
        g.gridx = 1; form.add(tfCant, g);

        JButton btnAgregar  = boton("+ Agregar ítem", COLOR_PRIMARIO);
        JButton btnConfirmar = boton("✔ Confirmar venta", COLOR_ACENTO);
        JButton btnCancelar  = boton("✖ Cancelar venta", COLOR_PELIGRO);

        JPanel botonesVenta = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botonesVenta.setOpaque(false);
        botonesVenta.add(btnAgregar); botonesVenta.add(btnConfirmar); botonesVenta.add(btnCancelar);
        g.gridx = 0; g.gridy = 2; g.gridwidth = 4; form.add(botonesVenta, g);

        // Carrito
        modeloCarrito = crearModelo(new String[]{"Producto","Cantidad","Precio unit.","Subtotal"});
        JPanel cardCarrito = crearCardTabla("Carrito actual", modeloCarrito);
        cardCarrito.setPreferredSize(new Dimension(0, 180));

        JPanel superior = new JPanel(new BorderLayout(8, 8));
        superior.setOpaque(false);
        superior.add(form, BorderLayout.NORTH);
        superior.add(cardCarrito, BorderLayout.CENTER);
        p.add(superior, BorderLayout.NORTH);

        // ── Historial de ventas ──
        modeloVentas = crearModelo(new String[]{"Código","Cliente","Fecha","Ítems","Total"});
        JPanel cardVentas = crearCardTabla("Historial de ventas", modeloVentas);

        JTextField tfBuscarV = new JTextField(20);
        JButton btnBuscarV   = boton("Buscar", COLOR_PRIMARIO);
        JButton btnDetalle   = boton("Ver detalle", new Color(0x8E44AD));
        JPanel barraV = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        barraV.setOpaque(false);
        barraV.add(new JLabel("Buscar:")); barraV.add(tfBuscarV);
        barraV.add(btnBuscarV); barraV.add(btnDetalle);
        cardVentas.add(barraV, BorderLayout.NORTH);

        p.add(cardVentas, BorderLayout.CENTER);
        refrescarTablaVentas();

        // ── Acciones ──
        btnAgregar.addActionListener(e -> {
            String dni = tfDni.getText().trim();
            String cod = tfProd.getText().trim();
            int cant;
            try { cant = Integer.parseInt(tfCant.getText().trim()); }
            catch (NumberFormatException ex) { error("Cantidad inválida."); return; }
            Cliente cli = cc.buscarCliente(dni);
            if (cli == null) { error("Cliente no encontrado."); return; }
            Producto prod = cp.buscarProducto(cod);
            if (prod == null) { error("Producto no encontrado."); return; }
            if (cant <= 0) { error("La cantidad debe ser mayor a 0."); return; }
            if (prod.getStock() < cant) { error("Stock insuficiente (disponible: " + prod.getStock() + ")."); return; }
            if (ventaActual == null) {
                String codVenta = "V" + (cv.getVentas().size() + 1);
                ventaActual = new Venta(codVenta, cli, LocalDate.now().toString());
            }
            ventaActual.agregarDetalle(new DetalleVenta(prod, cant));
            cp.descontarStock(cod, cant);
            refrescarCarrito();
            tfProd.setText(""); tfCant.setText("1");
            info("Ítem agregado.");
        });

        btnConfirmar.addActionListener(e -> {
            if (ventaActual == null || ventaActual.getDetalles().isEmpty()) {
                error("El carrito está vacío."); return;
            }
            if (cv.registrarVenta(ventaActual)) {
                info("Venta " + ventaActual.getCodigoVenta() + " registrada. Total: S/ "
                    + String.format("%.2f", ventaActual.calcularTotal()));
                ventaActual = null;
                modeloCarrito.setRowCount(0);
                tfDni.setText("");
                refrescarTablaVentas();
            } else error("No se pudo registrar la venta.");
        });

        btnCancelar.addActionListener(e -> {
            if (ventaActual == null) { error("No hay venta en curso."); return; }
            // Devolver stock
            for (DetalleVenta d : ventaActual.getDetalles())
                cp.actualizarStock(d.getProducto().getCodigo(),
                    d.getProducto().getStock() + d.getCantidad());
            ventaActual = null;
            modeloCarrito.setRowCount(0);
            tfDni.setText("");
            info("Venta cancelada.");
        });

        btnBuscarV.addActionListener(e -> {
            String q = tfBuscarV.getText().trim().toLowerCase();
            modeloVentas.setRowCount(0);
            for (Venta v : cv.getVentas()) {
                if (v.getCodigoVenta().toLowerCase().contains(q)
                    || v.getCliente().getNombres().toLowerCase().contains(q))
                    modeloVentas.addRow(filaVenta(v));
            }
        });

        btnDetalle.addActionListener(e -> {
            JTable tabla = obtenerTabla(cardVentas);
            int fila = tabla.getSelectedRow();
            if (fila < 0) { error("Selecciona una venta."); return; }
            String cod = (String) modeloVentas.getValueAt(fila, 0);
            Venta v = cv.buscarVenta(cod);
            if (v != null) mostrarDetalleVenta(v);
        });

        return p;
    }

    private void refrescarCarrito() {
        modeloCarrito.setRowCount(0);
        if (ventaActual == null) return;
        for (DetalleVenta d : ventaActual.getDetalles())
            modeloCarrito.addRow(new Object[]{
                d.getProducto().getNombre(), d.getCantidad(),
                String.format("S/ %.2f", d.getProducto().getPrecio()),
                String.format("S/ %.2f", d.calcularSubtotal())
            });
    }

    private Object[] filaVenta(Venta v) {
        return new Object[]{v.getCodigoVenta(), v.getCliente().getNombres(),
            v.getFecha(), v.getDetalles().size(),
            String.format("S/ %.2f", v.calcularTotal())};
    }

    private void refrescarTablaVentas() {
        modeloVentas.setRowCount(0);
        ArrayList<Venta> ventas = cv.getVentas();
        for (int i = ventas.size() - 1; i >= 0; i--)
            modeloVentas.addRow(filaVenta(ventas.get(i)));
    }

    private void mostrarDetalleVenta(Venta v) {
        StringBuilder sb = new StringBuilder();
        sb.append("Venta: ").append(v.getCodigoVenta()).append("\n");
        sb.append("Fecha: ").append(v.getFecha()).append("\n");
        sb.append("Cliente: ").append(v.getCliente().getNombres())
          .append(" (DNI: ").append(v.getCliente().getDni()).append(")\n\n");
        sb.append("Detalle:\n");
        for (DetalleVenta d : v.getDetalles())
            sb.append("  • ").append(d.getProducto().getNombre())
              .append(" x").append(d.getCantidad())
              .append(" = S/ ").append(String.format("%.2f", d.calcularSubtotal())).append("\n");
        sb.append("\nTOTAL: S/ ").append(String.format("%.2f", v.calcularTotal()));
        JOptionPane.showMessageDialog(this, sb.toString(), "Detalle de venta", JOptionPane.INFORMATION_MESSAGE);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════════════════════════
    private JPanel crearCard(String titulo) {
        JPanel card = new JPanel();
        card.setBackground(COLOR_PANEL);
        card.setBorder(new CompoundBorder(
            new LineBorder(COLOR_BORDE, 1, true),
            BorderFactory.createEmptyBorder(12, 14, 14, 14)
        ));
        card.setLayout(new BorderLayout());
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(FUENTE_TITULO);
        lbl.setForeground(COLOR_TEXTO);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        card.add(lbl, BorderLayout.NORTH);
        return card;
    }

    private JPanel crearCardTabla(String titulo, DefaultTableModel modelo) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(COLOR_PANEL);
        card.setBorder(new CompoundBorder(
            new LineBorder(COLOR_BORDE, 1, true),
            BorderFactory.createEmptyBorder(10, 12, 12, 12)
        ));
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(FUENTE_TITULO);
        lbl.setForeground(COLOR_TEXTO);
        card.add(lbl, BorderLayout.NORTH);

        JTable tabla = new JTable(modelo);
        tabla.setFont(FUENTE_NORMAL);
        tabla.getTableHeader().setFont(FUENTE_PEQUENA);
        tabla.setRowHeight(26);
        tabla.setGridColor(COLOR_BORDE);
        tabla.setSelectionBackground(new Color(0xD6EAF8));
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setBackground(new Color(0xECF0F1));
        tabla.setDefaultEditor(Object.class, null); // no editable

        card.add(new JScrollPane(tabla), BorderLayout.CENTER);
        return card;
    }

    /** Obtiene la JTable dentro de un cardTabla */
    private JTable obtenerTabla(JPanel card) {
        for (Component c : card.getComponents())
            if (c instanceof JScrollPane)
                return (JTable) ((JScrollPane) c).getViewport().getView();
        return null;
    }

    private DefaultTableModel crearModelo(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JTextField campo() {
        JTextField tf = new JTextField(14);
        tf.setFont(FUENTE_NORMAL);
        tf.setBorder(new CompoundBorder(
            new LineBorder(COLOR_BORDE, 1, true),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        return tf;
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE_PEQUENA);
        l.setForeground(COLOR_SUBTEXTO);
        l.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 4));
        return l;
    }

    private JButton boton(String texto, Color fondo) {
        JButton b = new JButton(texto);
        b.setFont(FUENTE_NORMAL);
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        b.setOpaque(true);
        return b;
    }

    private GridBagConstraints gbc() {
        GridBagConstraints g = new GridBagConstraints();
        g.insets  = new Insets(5, 4, 5, 4);
        g.anchor  = GridBagConstraints.WEST;
        g.fill    = GridBagConstraints.HORIZONTAL;
        return g;
    }

    private void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ── Datos de prueba (igual que la clase original) ──────────────────────────
    private void cargarDatosPrueba() {
        cp.registrarProducto(new ProductoAbarrote("P001", "Arroz",  4.50, 20, "Costeño"));
        cp.registrarProducto(new ProductoPerecible("P002", "Leche", 4.20, 15, "2026-12-30"));
        Cliente c = new Cliente();
        c.setDni("12345678"); c.setNombres("Juan Perez");
        c.setTelefono("987654321"); c.setCorreo("juan@gmail.com");
        cc.registrarCliente(c);
    }

    // ── Punto de entrada ───────────────────────────────────────────────────────
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(MarketPlusGUI::new);
    }
}
