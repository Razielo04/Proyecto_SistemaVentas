package Vista;
import Modelo.*;
import Control.*;
import Servidor.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;
import javax.swing.JComboBox;
import javax.swing.JList;
import java.io.*;
import java.time.*;
import java.text.*;
import java.util.*;
import java.net.*;
public class VentasPOO extends javax.swing.JFrame {
        //Variables Globales
        Inventario inventario = new Inventario();
        Ventas ventas = new Ventas();
        GestorPedidos gestor = new GestorPedidos();
        GestorClientes clinte = new GestorClientes();
        GestorVentas gestorv = new GestorVentas();
        GestorReporte gestorR = new GestorReporte();
        private Vendedor vendedor = new Vendedor();
        private BufferedReader entrada;  // BufferedReader para recibir datos del servidor
        private PrintWriter salida;  // PrintWriter para enviar datos al servidor
        private LoginVent loginVent;
        private Socket socket;
        private String nombreVendedor;
        private String ipServidor;
        private int puertoServidor;
        DefaultTableModel modeloTabla;
        DefaultTableModel modeloPedidos;
        final int CANTIDAD_RELLENOA1 = 20;
        final int CANTIDAD_RELLENOA2 = 15;
        final int CANTIDAD_RELLENOA3 = 10;
        final int CANTIDAD_RELLENOA4 = 30;
        final int CANTIDAD_RELLENOA5 = 12;

        public VentasPOO(String usuarioLogueado, String ip, String port, LoginVent login) {
            this();
            this.nombreVendedor = usuarioLogueado;
            this.ipServidor = ip;
            try {
            this.puertoServidor = Integer.parseInt(port);
            } catch(NumberFormatException e) {
            this.puertoServidor = 1500; // Puerto por defecto si falla
            }
            this.loginVent = login; 
            actualizarPanelInfoVentas(); 
        }
        public VentasPOO() {
        initComponents();
        inventario = new Inventario();
        ventas = new Ventas();
        //Tabla de ventas
        modeloTabla = new DefaultTableModel();
        modeloTabla.addColumn("Cantidad");
        modeloTabla.addColumn("ID Prod");
        modeloTabla.addColumn("Descripción");
        modeloTabla.addColumn("Precio U");
        modeloTabla.addColumn("Total");

        tablaV.setModel(modeloTabla);
        
        //Tabla de pedidos
        modeloPedidos = new DefaultTableModel();
        modeloPedidos.addColumn("Cantidad");
        modeloPedidos.addColumn("id Prod");
        modeloPedidos.addColumn("Descripción");
        
        tablaV1.setModel(modeloPedidos);

        
        // PRUEBA: productos de ejemplo
        inventario.agregarProducto(new Producto("A1", "Coca Cola", 18.50, 20, "Coca-Cola FEMSA"));
        inventario.agregarProducto(new Producto("A2", "Galletas Oreo", 12.00, 15, "Gamesa"));
        inventario.agregarProducto(new Producto("A3", "Sabritas", 17.00, 10, "Sabritas"));
        inventario.agregarProducto(new Producto("A4", "Agua 600ml", 10.00, 30, "Bonafont"));    
        inventario.agregarProducto(new Producto("A5", "Gansito", 20.00, 12, "Marinela"));
        clinte.limpiarArchivo();
        cargarClientesCombo();
        limpiarComboClientes();
        comboClientes.addActionListener(e -> actualizarPanelInfoVentas());
        cargarFechaHoraActual();  
        //Centrar ventana
        this.setLocationRelativeTo(null);
    }
    private int obtenerCantidadRelleno(String id) {
    switch (id) {
        case "A1": return CANTIDAD_RELLENOA1;
        case "A2": return CANTIDAD_RELLENOA2;
        case "A3": return CANTIDAD_RELLENOA3;
        case "A4": return CANTIDAD_RELLENOA4;
        case "A5": return CANTIDAD_RELLENOA5;
        default: return 0;
    }
}
private void actualizarTablaVentas() {
    DefaultTableModel model = (DefaultTableModel) tablaV.getModel();
    model.setRowCount(0); // limpiar tabla

    for (Producto p : ventas.getCarrito()) {
        // En tu diseño: columna 0=Cantidad, 1=ID Prod, 2=Descripción, 3=Precio U, 4=Total
        int cantidad = p.getStock(); // en el "carrito" guardas cantidad en stock
        String id = p.getId();
        String nombre = p.getNombre();
        double precio = p.getPrecio();
        double totalProducto = precio * cantidad;
        
        Object fila[] = {
            cantidad,      // Cantidad
            id,            // ID Prod
            nombre,        // Descripción
            precio,        // Precio U
            totalProducto  // Total
        };

        model.addRow(fila);
    }

    // Mostrar total (formatea a 2 decimales opcionalmente)
    txtPagar.setText(String.format("%.2f", ventas.getTotal()));
}

private void cargarClientesCombo(){
    comboClientes.removeAllItems();
    comboClientes.addItem("Seleccione cliente...");
    File archivo = new File("Clientes.txt");
    //Pruebas System.out.println("Ruta buscada: " + archivo.getAbsolutePath());

    if (!archivo.exists()) {
        System.out.println("El archivo NO existe aún.");
        return;
    }
    try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
        String linea;
        while ((linea = br.readLine()) != null) {
            String datos[] = linea.split(",");
            comboClientes.addItem(datos[1]); // Alias
        }
    } catch (Exception e) {
        System.out.println("Error al cargar clientes: " + e.getMessage());
    }    
}
private void limpiarComboClientes() {
    comboClientes.removeAllItems();
    comboClientes.addItem("Seleccione cliente...");
    comboClientes.setSelectedIndex(0);
}
private void actualizarPanelInfoVentas(){
    //Cliente seleccionado
    String clienteSelec = (String) comboClientes.getSelectedItem();
    if(clienteSelec != null){
        clienteP.setText("Cliente: "+clienteSelec);
    }
    cantProd.setText("Cant Prod: " + ventas.getCarrito().size());
    //Vendedor sin assignar
    vendedorP.setText("Vendedor: "+ nombreVendedor);
}
private void actualizarTablaPedidos() {
    DefaultTableModel model = (DefaultTableModel) tablaV1.getModel();
    model.setRowCount(0); // limpiar

    for (Pedidos ped : gestor.getPedidos()) {
        String id = ped.getIdProdcucto();
        int cantidad = ped.getCantidad();
        Producto p = inventario.buscarPorId(id);
        String nombre = (p != null) ? p.getNombre() : "Desconocido";

        Object fila[] = { cantidad, id, nombre };
        model.addRow(fila);
    }
}
private void actualizarPanelPedidosInfo(){
    // Si no hay pedidos, no intentes acceder al último
    if (gestor.getPedidos().isEmpty()) {
    sucursalPedido.setText("Sucursal: [Sin datos]");
    return;
    }
    // Número de pedidos agregados
    numPedido.setText("N°Pedido: " + gestor.getPedidos().size());
    // Cantidad total sumada de todos los pedidos
    int total = 0;
    for (Pedidos p : gestor.getPedidos()) {
        total += p.getCantidad();
    }
    cantPro.setText("Cant Prod: " + total);
    // Tomar el último pedido agregado
    Pedidos ultimo = gestor.getPedidos().get(gestor.getPedidos().size() - 1);
    // Buscar el producto
    Producto p = inventario.buscarPorId(ultimo.getIdProdcucto());
    if (p != null) {
        sucursalPedido.setText("Sucursal: " + p.getSucursal());
    }
    
}
private void cargarFechaHoraActual() {
    java.util.Date fechaActual = new java.util.Date();

    java.text.SimpleDateFormat formatoFecha =
            new java.text.SimpleDateFormat("dd-MM-yyyy");

    java.text.SimpleDateFormat formatoHora =
            new java.text.SimpleDateFormat("HH:mm");

    txtfecha.setText(formatoFecha.format(fechaActual));
    txtFecha.setText(formatoFecha.format(fechaActual));
    txtfecha1.setText(formatoFecha.format(fechaActual));
    txtHora.setText(formatoHora.format(fechaActual));
}
/*private List<String> construirReporte(){
    List<String> reporte = new ArrayList<>();

    reporte.add("==== REPORTE GENERAL DEL SISTEMA ====");
    reporte.add("Sucursal: " + txtSu.getText());
    reporte.add("Cliente: " + comboClientes.getSelectedItem());
    reporte.add("------------------------------------");
    reporte.add("PRODUCTOS VENDIDOS:");

    for (Producto p : ventas.getCarrito()) {
        String linea =
              p.getId() + " | "
            + p.getNombre() + " | Cant: "
            + p.getStock() + " | $"
            + p.getPrecio() + " | Total: $"
            + (p.getStock() * p.getPrecio());

        reporte.add(linea);
    }

    reporte.add("------------------------------------");
    reporte.add("TOTAL A PAGAR: $" + ventas.getTotal());
    reporte.add(" ");
    reporte.add("PEDIDOS REALIZADOS:");

    for (Pedidos ped : gestor.getPedidos()) {
        Producto p = inventario.buscarPorId(ped.getIdProdcucto());
        String nombre = (p != null) ? p.getNombre() : "Desconocido";

        String linea =
              ped.getIdProdcucto() + " | "
            + nombre + " | Cantidad: "
            + ped.getCantidad();

        reporte.add(linea);
    }

    reporte.add("------------------------------------");
    reporte.add("FIN DEL REPORTE");

    return reporte;
}*/

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        PanelVent = new javax.swing.JTabbedPane();
        pnlVentas = new javax.swing.JPanel();
        lblIdProd = new javax.swing.JLabel();
        name = new javax.swing.JLabel();
        txtidpro = new javax.swing.JTextField();
        txtname = new javax.swing.JTextField();
        btnBusc = new javax.swing.JButton();
        idprod = new javax.swing.JLabel();
        stock = new javax.swing.JLabel();
        cant = new javax.swing.JLabel();
        txtprecio = new javax.swing.JTextField();
        txtstock = new javax.swing.JTextField();
        txtcant = new javax.swing.JTextField();
        nventa = new javax.swing.JLabel();
        fecha = new javax.swing.JLabel();
        cliente = new javax.swing.JLabel();
        txtnventa = new javax.swing.JTextField();
        txtfecha = new javax.swing.JTextField();
        btnAgre = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaV = new javax.swing.JTable();
        btnLimp = new javax.swing.JButton();
        btnPagar = new javax.swing.JButton();
        panelInfo = new javax.swing.JPanel();
        cantProd = new javax.swing.JLabel();
        vendedorP = new javax.swing.JLabel();
        clienteP = new javax.swing.JLabel();
        totalApagar = new javax.swing.JLabel();
        txtPagar = new javax.swing.JTextField();
        comboClientes = new javax.swing.JComboBox<>();
        pnlPedidos = new javax.swing.JPanel();
        idProd1 = new javax.swing.JLabel();
        txtIdProd_Pedidos = new javax.swing.JTextField();
        name1 = new javax.swing.JLabel();
        txtNombreProd_Pedido = new javax.swing.JTextField();
        btnBusc1 = new javax.swing.JButton();
        fecha1 = new javax.swing.JLabel();
        txtfecha1 = new javax.swing.JTextField();
        nventa1 = new javax.swing.JLabel();
        txtnventa1 = new javax.swing.JTextField();
        btnAgre1 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaV1 = new javax.swing.JTable();
        jPanel4 = new javax.swing.JPanel();
        numPedido = new javax.swing.JLabel();
        sucursalPedido = new javax.swing.JLabel();
        cantPro = new javax.swing.JLabel();
        solicitar = new javax.swing.JButton();
        pnlClientes = new javax.swing.JPanel();
        ID = new javax.swing.JLabel();
        txtID = new javax.swing.JTextField();
        alias = new javax.swing.JLabel();
        txtdirec = new javax.swing.JTextField();
        nOmbre = new javax.swing.JLabel();
        txtalias = new javax.swing.JTextField();
        direcc = new javax.swing.JLabel();
        txtnom = new javax.swing.JTextField();
        tel = new javax.swing.JLabel();
        txttel = new javax.swing.JTextField();
        regis = new javax.swing.JButton();
        Enviar = new javax.swing.JPanel();
        sucursAL = new javax.swing.JLabel();
        txtSu = new javax.swing.JTextField();
        fechA = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        archivo = new javax.swing.JLabel();
        txtFile = new javax.swing.JTextField();
        hora = new javax.swing.JLabel();
        txtHora = new javax.swing.JTextField();
        btnCarga = new javax.swing.JButton();
        btnenvSer = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("VentasPOO");

        lblIdProd.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        lblIdProd.setText("id Prod:");

        name.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        name.setText("Nombre: ");

        txtidpro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtidproActionPerformed(evt);
            }
        });

        txtname.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtnameActionPerformed(evt);
            }
        });

        btnBusc.setText("Buscar");
        btnBusc.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscActionPerformed(evt);
            }
        });

        idprod.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        idprod.setText("Precio");

        stock.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        stock.setText("Stock");

        cant.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        cant.setText("Cant:");

        txtprecio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtprecioActionPerformed(evt);
            }
        });

        txtstock.setText("0");

        txtcant.setText("0");
        txtcant.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtcantActionPerformed(evt);
            }
        });

        nventa.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        nventa.setText("N°Venta:");

        fecha.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        fecha.setText("Fecha:");

        cliente.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        cliente.setText("Cliente:");

        txtnventa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtnventaActionPerformed(evt);
            }
        });

        txtfecha.setText("DD/MM/AA");
        txtfecha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtfechaActionPerformed(evt);
            }
        });

        btnAgre.setText("Agregar");
        btnAgre.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgreActionPerformed(evt);
            }
        });

        tablaV.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Cantidad", "id Prod", "Descripción", "Precio U", "Total"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        tablaV.setColumnSelectionAllowed(true);
        jScrollPane1.setViewportView(tablaV);
        tablaV.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        btnLimp.setText("Limpiar");
        btnLimp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpActionPerformed(evt);
            }
        });

        btnPagar.setText("Pagar");
        btnPagar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPagarActionPerformed(evt);
            }
        });

        panelInfo.setForeground(new java.awt.Color(255, 255, 255));

        cantProd.setText("Cant Prod: 0");

        vendedorP.setText("Vendedor: [Vendedor]");

        clienteP.setText("Cliente: [Clientes]");

        javax.swing.GroupLayout panelInfoLayout = new javax.swing.GroupLayout(panelInfo);
        panelInfo.setLayout(panelInfoLayout);
        panelInfoLayout.setHorizontalGroup(
            panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInfoLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(vendedorP, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(clienteP, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cantProd, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        panelInfoLayout.setVerticalGroup(
            panelInfoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(panelInfoLayout.createSequentialGroup()
                .addComponent(cantProd)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(clienteP)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(vendedorP)
                .addGap(43, 43, 43))
        );

        totalApagar.setText("Total a pagar:");

        txtPagar.setText("0.0");

        comboClientes.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5", "Item 6", "Item 7", "Item 8", "Item 9", "Item 10" }));
        comboClientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                comboClientesActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlVentasLayout = new javax.swing.GroupLayout(pnlVentas);
        pnlVentas.setLayout(pnlVentasLayout);
        pnlVentasLayout.setHorizontalGroup(
            pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlVentasLayout.createSequentialGroup()
                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlVentasLayout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlVentasLayout.createSequentialGroup()
                                .addComponent(lblIdProd)
                                .addGap(95, 95, 95))
                            .addGroup(pnlVentasLayout.createSequentialGroup()
                                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlVentasLayout.createSequentialGroup()
                                        .addComponent(name)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtname, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(btnAgre)
                                    .addComponent(txtidpro, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(27, 27, 27)))
                        .addComponent(btnBusc)
                        .addGap(18, 18, 18)
                        .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlVentasLayout.createSequentialGroup()
                                .addComponent(cant, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtcant, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlVentasLayout.createSequentialGroup()
                                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(idprod, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(stock, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(pnlVentasLayout.createSequentialGroup()
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtstock, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlVentasLayout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(txtprecio, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addGap(59, 59, 59)
                        .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cliente)
                            .addGroup(pnlVentasLayout.createSequentialGroup()
                                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(fecha)
                                    .addComponent(nventa))
                                .addGap(15, 15, 15)
                                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtfecha, javax.swing.GroupLayout.DEFAULT_SIZE, 93, Short.MAX_VALUE)
                                    .addComponent(txtnventa)))))
                    .addGroup(pnlVentasLayout.createSequentialGroup()
                        .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlVentasLayout.createSequentialGroup()
                                .addGap(80, 80, 80)
                                .addComponent(btnLimp)
                                .addGap(60, 60, 60)
                                .addComponent(btnPagar)
                                .addGap(120, 120, 120))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlVentasLayout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                        .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(totalApagar)
                            .addComponent(panelInfo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtPagar)
                            .addComponent(comboClientes, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        pnlVentasLayout.setVerticalGroup(
            pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlVentasLayout.createSequentialGroup()
                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlVentasLayout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblIdProd)
                            .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtidpro, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(btnBusc)
                                .addComponent(idprod)
                                .addComponent(txtprecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlVentasLayout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtfecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(fecha))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(name)
                    .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtname, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(stock)
                        .addComponent(nventa)
                        .addComponent(txtnventa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(txtstock, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cant)
                    .addComponent(txtcant, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cliente)
                    .addComponent(btnAgre, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(pnlVentasLayout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(41, 41, 41)
                        .addGroup(pnlVentasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnLimp, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnPagar, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(pnlVentasLayout.createSequentialGroup()
                        .addComponent(comboClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(panelInfo, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(totalApagar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtPagar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        PanelVent.addTab("Ventas", pnlVentas);

        idProd1.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        idProd1.setText("id Prod:");

        txtIdProd_Pedidos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtIdProd_PedidosActionPerformed(evt);
            }
        });

        name1.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        name1.setText("Nombre: ");

        txtNombreProd_Pedido.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        txtNombreProd_Pedido.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNombreProd_PedidoActionPerformed(evt);
            }
        });

        btnBusc1.setText("Buscar");
        btnBusc1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBusc1ActionPerformed(evt);
            }
        });

        fecha1.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        fecha1.setText("Fecha:");

        txtfecha1.setText("DD/MM/AA");
        txtfecha1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtfecha1ActionPerformed(evt);
            }
        });

        nventa1.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        nventa1.setText("N°Venta:");

        txtnventa1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtnventa1ActionPerformed(evt);
            }
        });

        btnAgre1.setText("Agregar");
        btnAgre1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAgre1ActionPerformed(evt);
            }
        });

        tablaV1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cantidad", "id Prod", "Descripción"
            }
        ));
        jScrollPane2.setViewportView(tablaV1);
        tablaV1.getColumnModel().getSelectionModel().setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);

        jPanel4.setForeground(new java.awt.Color(255, 255, 255));

        numPedido.setText("N°Pedido: 0");

        sucursalPedido.setText("Sucursal: [Sucursal]");

        cantPro.setText("Cant Prod:  0");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(sucursalPedido, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(numPedido, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cantPro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addComponent(numPedido)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cantPro)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(sucursalPedido)
                .addGap(43, 43, 43))
        );

        solicitar.setText("Solicitar");
        solicitar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                solicitarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlPedidosLayout = new javax.swing.GroupLayout(pnlPedidos);
        pnlPedidos.setLayout(pnlPedidosLayout);
        pnlPedidosLayout.setHorizontalGroup(
            pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPedidosLayout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPedidosLayout.createSequentialGroup()
                        .addComponent(btnAgre1)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlPedidosLayout.createSequentialGroup()
                        .addGroup(pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlPedidosLayout.createSequentialGroup()
                                .addComponent(idProd1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtIdProd_Pedidos, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnBusc1))
                            .addGroup(pnlPedidosLayout.createSequentialGroup()
                                .addComponent(name1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtNombreProd_Pedido, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(140, 140, 140)
                        .addGroup(pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(pnlPedidosLayout.createSequentialGroup()
                                .addComponent(fecha1)
                                .addGap(18, 18, 18)
                                .addComponent(txtfecha1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlPedidosLayout.createSequentialGroup()
                                .addComponent(nventa1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtnventa1))))
                        .addGap(0, 37, Short.MAX_VALUE))))
            .addGroup(pnlPedidosLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(solicitar)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 375, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlPedidosLayout.setVerticalGroup(
            pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPedidosLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(idProd1)
                    .addComponent(txtIdProd_Pedidos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBusc1)
                    .addComponent(fecha1)
                    .addComponent(txtfecha1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(name1)
                    .addGroup(pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtNombreProd_Pedido, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(nventa1)
                        .addComponent(txtnventa1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(35, 35, 35)
                .addComponent(btnAgre1, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlPedidosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(solicitar)
                .addGap(26, 26, 26))
        );

        PanelVent.addTab("Pedidos", pnlPedidos);

        ID.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        ID.setText("ID:");

        alias.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        alias.setText("Alias:");

        nOmbre.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        nOmbre.setText("Nombre:");

        txtalias.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtaliasActionPerformed(evt);
            }
        });

        direcc.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        direcc.setText("Direccion:");

        txtnom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtnomActionPerformed(evt);
            }
        });

        tel.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        tel.setText("Tel:");

        regis.setText("Registrar");
        regis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                regisActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlClientesLayout = new javax.swing.GroupLayout(pnlClientes);
        pnlClientes.setLayout(pnlClientesLayout);
        pnlClientesLayout.setHorizontalGroup(
            pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClientesLayout.createSequentialGroup()
                .addGap(143, 143, 143)
                .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlClientesLayout.createSequentialGroup()
                        .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(ID)
                            .addComponent(alias)
                            .addComponent(nOmbre))
                        .addGap(18, 18, Short.MAX_VALUE)
                        .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtalias, javax.swing.GroupLayout.DEFAULT_SIZE, 159, Short.MAX_VALUE)
                            .addComponent(txtID)
                            .addComponent(txtnom)))
                    .addGroup(pnlClientesLayout.createSequentialGroup()
                        .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(direcc)
                            .addComponent(tel))
                        .addGap(18, 18, 18)
                        .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txttel, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtdirec, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(regis))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap(197, Short.MAX_VALUE))
        );
        pnlClientesLayout.setVerticalGroup(
            pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClientesLayout.createSequentialGroup()
                .addGap(44, 44, 44)
                .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ID)
                    .addComponent(txtID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(alias)
                    .addComponent(txtalias, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(25, 25, 25)
                .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nOmbre)
                    .addComponent(txtnom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(30, 30, 30)
                .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(direcc)
                    .addComponent(txtdirec, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(pnlClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tel)
                    .addComponent(txttel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addComponent(regis)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        PanelVent.addTab("Clientes", pnlClientes);

        sucursAL.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        sucursAL.setText("Sucursal:");

        txtSu.setText("Sucursal");
        txtSu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSuActionPerformed(evt);
            }
        });

        fechA.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        fechA.setText("Fecha: ");

        txtFecha.setText("DD-MM-AA");

        archivo.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        archivo.setText("Archivo:");

        txtFile.setText("FileName");

        hora.setFont(new java.awt.Font("Dialog", 0, 12)); // NOI18N
        hora.setText("Hora:");

        txtHora.setText("HH:MM");
        txtHora.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtHoraActionPerformed(evt);
            }
        });

        btnCarga.setText("CargarArchivo");
        btnCarga.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargaActionPerformed(evt);
            }
        });

        btnenvSer.setText("Enviar a Servidor");
        btnenvSer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnenvSerActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout EnviarLayout = new javax.swing.GroupLayout(Enviar);
        Enviar.setLayout(EnviarLayout);
        EnviarLayout.setHorizontalGroup(
            EnviarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(EnviarLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(EnviarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(EnviarLayout.createSequentialGroup()
                        .addComponent(sucursAL)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtSu, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(EnviarLayout.createSequentialGroup()
                        .addComponent(fechA)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(EnviarLayout.createSequentialGroup()
                        .addComponent(archivo)
                        .addGap(18, 18, 18)
                        .addGroup(EnviarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnCarga)
                            .addComponent(txtFile))))
                .addGap(78, 78, 78)
                .addGroup(EnviarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(EnviarLayout.createSequentialGroup()
                        .addComponent(hora)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtHora, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnenvSer))
                .addContainerGap(181, Short.MAX_VALUE))
        );
        EnviarLayout.setVerticalGroup(
            EnviarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(EnviarLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(EnviarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(sucursAL)
                    .addComponent(txtSu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addGroup(EnviarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(fechA)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(hora)
                    .addComponent(txtHora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(EnviarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(archivo)
                    .addComponent(txtFile, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(56, 56, 56)
                .addGroup(EnviarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCarga)
                    .addComponent(btnenvSer))
                .addContainerGap(111, Short.MAX_VALUE))
        );

        PanelVent.addTab("Enviar", Enviar);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(PanelVent, javax.swing.GroupLayout.PREFERRED_SIZE, 572, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(PanelVent))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnPagarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPagarActionPerformed
        // TODO add your handling code here:
    double total = ventas.getTotal();
    //Validar carrito vacio
    if (total == 0) {
        JOptionPane.showMessageDialog(this, "No hay productos en la venta");
        return;}
    //Validar cliente seleccionado
    if(comboClientes.getSelectedItem() == null){
        JOptionPane.showMessageDialog(this, "Selecciona un cliente");
       return;}
    String cliente = comboClientes.getSelectedItem().toString();
    //Guardar cada produto vendido con el nombre del cliente
    for (Modelo.Producto p : ventas.getCarrito()) {
    // Ahora le pasamos el producto 'p' Y TAMBIÉN 'nombreCliente'
    gestorv.guardarVenta(p, cliente); }
     //Mostar mensaje de confirmacion
    JOptionPane.showMessageDialog(this, 
            "Venta realizada\nCliente: " + cliente + "\nTotal pagado: $" + total);
    //Limpiar venta
    ventas.limpiarVenta();
    actualizarTablaVentas();
    comboClientes.setSelectedIndex(0);
    comboClientes.setSelectedIndex(-1);
    }//GEN-LAST:event_btnPagarActionPerformed

    private void btnLimpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpActionPerformed
        // TODO add your handling code here:
    ventas.limpiarVenta();
    actualizarTablaVentas();
    actualizarPanelInfoVentas();
    txtidpro.setText("");
    txtname.setText("");
    txtstock.setText("");
    txtcant.setText("");
    txtnventa.setText("");
    //txtfecha.setText("");
    txtprecio.setText("");
    
    comboClientes.setSelectedIndex(-1); //Limpieza seleccion del cliente
    }//GEN-LAST:event_btnLimpActionPerformed

    private void btnAgreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgreActionPerformed
    String id = txtidpro.getText().trim();
    String cantStr = txtcant.getText().trim();
    if (id.isEmpty() || cantStr.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Llena todos los campos");
        return;
    }
    int cantidad;
    try {
        cantidad = Integer.parseInt(cantStr);
         if (cantidad <= 0) {
        JOptionPane.showMessageDialog(this, "¡Oye! No puedes vender 0 ni negativos >:c.");
        return; // Detiene el código aquí
         }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Cantidad inválida");
        return;
    }
    Producto p = inventario.buscarPorId(id);

    if (p == null) {
        JOptionPane.showMessageDialog(this, "Primero busca un producto válido");
        return;
    }
    boolean ok = ventas.agregarProducto(p, cantidad);
    if (!ok) {
        JOptionPane.showMessageDialog(this, "No hay suficiente stock");
        return;
    }
    actualizarTablaVentas();
    actualizarPanelInfoVentas();
    JOptionPane.showMessageDialog(this, "Producto agregado al carrito");
    }//GEN-LAST:event_btnAgreActionPerformed

    private void txtfechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfechaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtfechaActionPerformed

    private void txtnventaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtnventaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtnventaActionPerformed

    private void txtnameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtnameActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtnameActionPerformed

    private void txtidproActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtidproActionPerformed
        // TODO add your handling code here:
        String idProducto=txtidpro.getText();
        
    }//GEN-LAST:event_txtidproActionPerformed

    private void txtIdProd_PedidosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtIdProd_PedidosActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtIdProd_PedidosActionPerformed

    private void txtNombreProd_PedidoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNombreProd_PedidoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNombreProd_PedidoActionPerformed

    private void txtfecha1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtfecha1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtfecha1ActionPerformed

    private void txtnventa1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtnventa1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtnventa1ActionPerformed

    private void btnAgre1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAgre1ActionPerformed
        // TODO add your handling code here:
    String id = txtIdProd_Pedidos.getText();
    Producto p = inventario.buscarPorId(id);
    if (id.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Ingrese un ID de producto :s.");
        return;
    }
    int cantidad = obtenerCantidadRelleno(id);
    Pedidos pedido = new Pedidos(id, cantidad);
    gestor.agregarPedido(pedido);
      actualizarTablaPedidos();
      actualizarPanelPedidosInfo();

    }//GEN-LAST:event_btnAgre1ActionPerformed

    private void txtaliasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtaliasActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtaliasActionPerformed

    private void txtHoraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHoraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHoraActionPerformed

    private void txtSuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSuActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtSuActionPerformed

    private void txtnomActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtnomActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtnomActionPerformed

    private void solicitarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_solicitarActionPerformed
    // TODO add your handling code here:
        // 1. Validar si hay algo que pedir
    if (gestor.getPedidos().isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "No hay pedidos en la lista para solicitar.");
        return;
    }

    // 2. [NUEVO] GUARDAR EN HISTORIAL (LOG)
    // Guardamos: ID, CANTIDAD, FECHA_HORA, SUCURSAL
    try (java.io.BufferedWriter bw = new java.io.BufferedWriter(new java.io.FileWriter("pedidos_log.txt", true))) {
    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm");
    String fecha = sdf.format(new java.util.Date());
    for (int i = 0; i < gestor.getPedidos().size(); i++) {
        var pedido = gestor.getPedidos().get(i);
        
        // 1. Buscamos el producto original en el inventario para saber su proveedor
        Modelo.Producto prodOriginal = inventario.buscarPorId(pedido.getIdProdcucto());
        
        // 2. Obtenemos la sucursal del PROVEEDOR (ej: "Coca-Cola FEMSA"), no la nuestra
        String proveedor = (prodOriginal != null) ? prodOriginal.getSucursal() : "Proveedor Desconocido";

        // 3. Guardamos: ID, CANTIDAD, FECHA, PROVEEDOR
        bw.write(pedido.getIdProdcucto() + "," + 
                 pedido.getCantidad() + "," + 
                 fecha + "," + 
                 proveedor); // <--- CAMBIO CLAVE
        bw.newLine();
    }
    } catch (java.io.IOException e) {
        System.out.println("Error guardando log de pedidos: " + e.getMessage());
    }

    // 3. Simulación de envío al proveedor (Tu código original)
    for (Modelo.Pedidos ped : gestor.getPedidos()) {
        ped.procesar(inventario);   // Relleno del stock
    }

    javax.swing.JOptionPane.showMessageDialog(this,
        "¡Pedido Enviado y Guardado!\nSe ha registrado en el historial.");            

    // 4. Limpiar la tabla y la memoria
    modeloPedidos.setRowCount(0);
    gestor.getPedidos().clear();
    actualizarPanelPedidosInfo();
    
    }//GEN-LAST:event_solicitarActionPerformed

    private void btnBuscActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscActionPerformed
        // TODO add your handling code here
    //Obtencion del id
    String id = txtidpro.getText().trim();
    if (id.isEmpty()) {//Si no se llena ese campo
        JOptionPane.showMessageDialog(this, "Ingresa un ID de producto");
        return;
    }
    Producto p = inventario.buscarPorId(id); //Creacion del objeto de la clase Producto
    if (p != null) {
        txtname.setText(p.getNombre());
        txtstock.setText(String.valueOf(p.getStock()));
        txtprecio.setText(String.valueOf(p.getPrecio()));
    } else {
        JOptionPane.showMessageDialog(this, "Producto no encontrado :c");
    }
    }//GEN-LAST:event_btnBuscActionPerformed

    private void btnCargaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargaActionPerformed
       // TODO add your handling code here: 
    try {
        // --- CORRECCIÓN: Usamos Control.GestorVentas (Como debe ser) ---
        Control.GestorVentas gestorV = new Control.GestorVentas();
        Control.GestorReporte gestorR = new Control.GestorReporte();
        // 1. LEER HISTORIALES (VENTAS Y PEDIDOS)
        java.util.List<String[]> hVentas = gestorV.cargarArchivo();
        java.util.List<String[]> hPedidos = new java.util.ArrayList<>();
        
        java.io.File fPedidos = new java.io.File("pedidos_log.txt");
        if (fPedidos.exists()) {
            java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(fPedidos));
            String linea;
            while ((linea = br.readLine()) != null) hPedidos.add(linea.split(","));
            br.close();
        }
        if (hVentas.isEmpty() && hPedidos.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "No hay datos para el reporte.");
            return;
        }
        // 2. CONSTRUIR REPORTE
        java.util.List<String> rep = new java.util.ArrayList<>();
        rep.add("=======================================================================");
        rep.add("               REPORTE GENERAL DE BALANCE DIARIO               ");
        rep.add("=======================================================================");
        rep.add("Sucursal: " + txtSu.getText());
        rep.add("Fecha:    " + new java.util.Date());
        rep.add(" ");

        // SECCIÓN VENTAS (Con Cliente)
        rep.add(">>> VENTAS REALIZADAS");
        rep.add("-----------------------------------------------------------------------");
        rep.add(String.format("%-8s | %-15s | %-15s | %-8s", "ID", "Cliente", "Producto", "Total"));
        rep.add("-----------------------------------------------------------------------");
        // 1. Declarar la "alcancía" para el total
        double total = 0;

        // 2. Declarar las variables de control visual
        java.util.Map<String, String> mapaIds = new java.util.HashMap<>();
        int contadorVentas = 1;
        String ultimoIdProcesado = ""; 

        // 3. Empezamos el ciclo
        for (String[] v : hVentas) {
        try {
        String idOriginal = v[0]; 
        
        // Asignar número bonito (01, 02...)
        if (!mapaIds.containsKey(idOriginal)) {
            mapaIds.put(idOriginal, String.format("%02d", contadorVentas++));
        }
        String idBonito = mapaIds.get(idOriginal);
        
        // Variables para imprimir
        String idParaImprimir = "";
        String clienteParaImprimir = "";
        
        // Lógica de Agrupación (Para que se vea limpio)
        if (!idOriginal.equals(ultimoIdProcesado)) {
            // Es una venta nueva -> Mostramos ID y Cliente
            idParaImprimir = idBonito;
            clienteParaImprimir = (v.length > 6) ? v[6] : "General";
            
            ultimoIdProcesado = idOriginal; // Actualizamos memoria
        } else {
            // Es la misma venta (otro producto) -> Dejamos vacío
            idParaImprimir = "  "; 
            clienteParaImprimir = "  "; 
        }
        
        // Imprimir línea en el reporte
        rep.add(String.format("%-10s | %-15s | %-15s | $%s", 
                              idParaImprimir, 
                              clienteParaImprimir, 
                              v[2], 
                              v[5]));
                              
        // Sumar al total (Por esto necesitábamos la variable double total = 0 arriba)
        total += Double.parseDouble(v[5]);
        
        } catch (Exception e) { continue; }
        }
        rep.add("-----------------------------------------------------------------------");
        rep.add("TOTAL VENDIDO: $" + total);
        rep.add(" ");
        // SECCIÓN PEDIDOS
        rep.add(">>> PEDIDOS A PROVEEDOR (HISTORIAL)");
        rep.add("-----------------------------------------------------------------------");
        // Cambia "Sucursal" por "Proveedor" en el título
        rep.add(String.format("%-18s | %-10s | %-10s | %-20s", "Fecha", "ID Prod", "Cant", "Proveedor")); 
        rep.add("-----------------------------------------------------------------------");
for (String[] p : hPedidos) { 
    if(p.length >= 4) {
        // Aumentamos el espacio para el proveedor (de 15 a 20 caracteres)
        rep.add(String.format("%-18s | %-10s | %-10s | %-20s", p[2], p[0], p[1], p[3]));
    }
}
        rep.add("=======================================================================");

        // 3. GENERAR Y LIMPIAR
        String archivo = gestorR.generarReporte(rep);
        
        if (archivo != null) {
            txtFile.setText(archivo);
            
            // Pregunta de Corte de Caja
            int resp = javax.swing.JOptionPane.showConfirmDialog(this, 
                "Reporte creado: " + archivo + "\n\n¿Realizar CORTE DE CAJA?\n(Esto borrará el historial para mañana)", 
                "Cierre de Día", javax.swing.JOptionPane.YES_NO_OPTION);
            
            if (resp == javax.swing.JOptionPane.YES_OPTION) {
                // Borra ventas.txt
                gestorV.reiniciarHistorialVentas(); 
                // Borra pedidos_log.txt
                try { new java.io.FileWriter("pedidos_log.txt", false).close(); } catch(Exception e){}
                // Borra memoria RAM
                gestor.getPedidos().clear();
                
                javax.swing.JOptionPane.showMessageDialog(this, "Sistema reiniciado correctamente.");
            }
        }
    } catch (Exception e) { 
        e.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }
    }//GEN-LAST:event_btnCargaActionPerformed

    private void btnBusc1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBusc1ActionPerformed
    // TODO add your handling code here:
    String id = txtIdProd_Pedidos.getText().trim();
    if (id.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Ingrese un ID de producto :s.");
        return;
    }
    Producto p = inventario.buscarPorId(id);
    if (p == null) {
        JOptionPane.showMessageDialog(this, "Producto no encontrado :c.");
        return;
    }else{
        txtNombreProd_Pedido.setText(p.getNombre());
        sucursalPedido.setText("Sucursal: " + p.getSucursal());
         JOptionPane.showMessageDialog(this, "Producto encontrado :).");
    }
    }//GEN-LAST:event_btnBusc1ActionPerformed

    private void regisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_regisActionPerformed
        // TODO add your handling code here:
        String id = txtID.getText();
        String alias = txtalias.getText();
        String nombre = txtnom.getText();
        String direccion = txtdirec.getText();
        String telefono = txttel.getText();
        
        Cliente cliente= new Cliente(id, alias, nombre, direccion, telefono);
        JOptionPane.showMessageDialog(this, "Cliente registrado :)");
        comboClientes.removeAllItems();
        comboClientes.addItem("Seleccione cliente...");
        clinte.registrarClientes(cliente);
        //Carga en combo
        cargarClientesCombo();
        //Limpieza de campos
        txtID.setText("");
        txtalias.setText("");
        txtnom.setText("");
        txtdirec.setText("");
        txttel.setText("");
    
    }//GEN-LAST:event_regisActionPerformed

    private void txtprecioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtprecioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtprecioActionPerformed

    private void txtcantActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtcantActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtcantActionPerformed

    private void comboClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_comboClientesActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_comboClientesActionPerformed

    private void btnenvSerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnenvSerActionPerformed
        // TODO add your handling code here:
    // 1. Obtener datos de conexión
    String servidor = this.ipServidor;
    int puertoNum = this.puertoServidor;

    try {
        puertoNum = Integer.parseInt(loginVent.getPuerto());
    } catch (NumberFormatException e) {
        javax.swing.JOptionPane.showMessageDialog(this, "El puerto debe ser un número.");
        return;
    }
    // 2. ¿Qué archivo vamos a enviar? (Leemos la cajita de texto)
    String nombreArchivo = txtFile.getText();
    if (nombreArchivo.isEmpty() || nombreArchivo.equals("FileName")) {
        javax.swing.JOptionPane.showMessageDialog(this, "Primero genera un reporte (Botón CargarArchivo).");
        return;
    }
    // Buscamos el archivo en la carpeta "Reportes"
    java.io.File archivoParaEnviar = new java.io.File("Reportes/" + nombreArchivo);
    // Si no está ahí, intentamos en la raíz (por si acaso)
    if (!archivoParaEnviar.exists()) {
        archivoParaEnviar = new java.io.File(nombreArchivo);
    }
    if (!archivoParaEnviar.exists()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Error: No encuentro el archivo:\n" + nombreArchivo);
        return;
    }
    // 3. CONECTAR Y ENVIAR EL ARCHIVO REAL
    if (vendedor.conectar(servidor, puertoNum)) {
        try {
            // --- AQUÍ ESTÁ EL CAMBIO IMPORTANTE ---
            // Usamos enviarArchivo (para mandar el reporte), NO enviar (que es solo para chatear)
            vendedor.enviarArchivo(archivoParaEnviar); 
            // -------------------------------------
            javax.swing.JOptionPane.showMessageDialog(this, 
                "¡ÉXITO!\nSe envió el archivo al servidor:\n" + nombreArchivo);
                
        } catch (java.io.IOException e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Error enviando datos: " + e.getMessage());
        }
    } else {
        javax.swing.JOptionPane.showMessageDialog(this, 
            "No se pudo conectar al Servidor.\nRevisa la IP y que el servidor esté encendido.");
    }   
    }//GEN-LAST:event_btnenvSerActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel Enviar;
    private javax.swing.JLabel ID;
    private javax.swing.JTabbedPane PanelVent;
    private javax.swing.JLabel alias;
    private javax.swing.JLabel archivo;
    private javax.swing.JButton btnAgre;
    private javax.swing.JButton btnAgre1;
    private javax.swing.JButton btnBusc;
    private javax.swing.JButton btnBusc1;
    private javax.swing.JButton btnCarga;
    private javax.swing.JButton btnLimp;
    private javax.swing.JButton btnPagar;
    private javax.swing.JButton btnenvSer;
    private javax.swing.JLabel cant;
    private javax.swing.JLabel cantPro;
    private javax.swing.JLabel cantProd;
    private javax.swing.JLabel cliente;
    private javax.swing.JLabel clienteP;
    private javax.swing.JComboBox<String> comboClientes;
    private javax.swing.JLabel direcc;
    private javax.swing.JLabel fechA;
    private javax.swing.JLabel fecha;
    private javax.swing.JLabel fecha1;
    private javax.swing.JLabel hora;
    private javax.swing.JLabel idProd1;
    private javax.swing.JLabel idprod;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblIdProd;
    private javax.swing.JLabel nOmbre;
    private javax.swing.JLabel name;
    private javax.swing.JLabel name1;
    private javax.swing.JLabel numPedido;
    private javax.swing.JLabel nventa;
    private javax.swing.JLabel nventa1;
    private javax.swing.JPanel panelInfo;
    private javax.swing.JPanel pnlClientes;
    private javax.swing.JPanel pnlPedidos;
    private javax.swing.JPanel pnlVentas;
    private javax.swing.JButton regis;
    private javax.swing.JButton solicitar;
    private javax.swing.JLabel stock;
    private javax.swing.JLabel sucursAL;
    private javax.swing.JLabel sucursalPedido;
    private javax.swing.JTable tablaV;
    private javax.swing.JTable tablaV1;
    private javax.swing.JLabel tel;
    private javax.swing.JLabel totalApagar;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtFile;
    private javax.swing.JTextField txtHora;
    private javax.swing.JTextField txtID;
    private javax.swing.JTextField txtIdProd_Pedidos;
    private javax.swing.JTextField txtNombreProd_Pedido;
    private javax.swing.JTextField txtPagar;
    private javax.swing.JTextField txtSu;
    private javax.swing.JTextField txtalias;
    private javax.swing.JTextField txtcant;
    private javax.swing.JTextField txtdirec;
    private javax.swing.JTextField txtfecha;
    private javax.swing.JTextField txtfecha1;
    private javax.swing.JTextField txtidpro;
    private javax.swing.JTextField txtname;
    private javax.swing.JTextField txtnom;
    private javax.swing.JTextField txtnventa;
    private javax.swing.JTextField txtnventa1;
    private javax.swing.JTextField txtprecio;
    private javax.swing.JTextField txtstock;
    private javax.swing.JTextField txttel;
    private javax.swing.JLabel vendedorP;
    // End of variables declaration//GEN-END:variables
}

