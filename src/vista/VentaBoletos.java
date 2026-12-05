/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;
import java.math.BigDecimal;
import conexion.conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.sql.Statement;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;



public class VentaBoletos extends javax.swing.JFrame {
private final Map<String, Integer> viajesPorHorario = new HashMap<>();
private final Map<String, Integer> asientosPorNumero = new HashMap<>();   
private final int idUsuarioActual;
private final String nombreUsuarioActual;
private final String rolUsuarioActual;
private BigDecimal precioActual = BigDecimal.ZERO;

  public VentaBoletos() {
    this(0, "", "");
}

public VentaBoletos(int idUsuario, String nombreUsuario, String rol) {

    initComponents();
    btnVender.addActionListener(e -> registrarVenta());
    btnNuevoHorario.addActionListener(e -> abrirNuevoHorario());
    btnHistorial.addActionListener(e -> {
    HistorialVentas historial = new HistorialVentas();
    historial.setVisible(true);
});

    cmbAsiento.addActionListener(e -> actualizarPrecio());
    this.idUsuarioActual = idUsuario;
    this.nombreUsuarioActual = nombreUsuario;
    this.rolUsuarioActual = rol;
    
    // Mostrar el botón solamente al administrador
btnNuevoHorario.setVisible(
    "ADMINISTRADOR".equals(rolUsuarioActual)
        
        
);
btnCancelarBoleto.setVisible(
    "ADMINISTRADOR".equals(rolUsuarioActual)
);

btnCancelarBoleto.addActionListener(e -> {

    CancelarBoleto ventana =
        new CancelarBoleto(rolUsuarioActual);

    ventana.setVisible(true);
});

    setLocationRelativeTo(null);

    setDefaultCloseOperation(
        javax.swing.WindowConstants.EXIT_ON_CLOSE
    );

    cargarDestinos();
}

private void abrirNuevoHorario() {

    if (!"ADMINISTRADOR".equals(rolUsuarioActual)) {
        return;
    }

    NuevoHorario ventana = new NuevoHorario(rolUsuarioActual);

    ventana.addWindowListener(new WindowAdapter() {
        @Override
        public void windowClosed(WindowEvent e) {
            cargarHorarios();
            cargarAsientos();
        }
    });

    ventana.setVisible(true);
}



private void actualizarPrecio() {

    String horario = (String) cmbHorario.getSelectedItem();
    String asiento = (String) cmbAsiento.getSelectedItem();

    if (horario == null || asiento == null
            || !viajesPorHorario.containsKey(horario)
            || !asientosPorNumero.containsKey(asiento)) {

        precioActual = BigDecimal.ZERO;
        lblPrecio.setText("TOTAL: $0.00");
        return;
    }

    int idViaje = viajesPorHorario.get(horario);

    String sql = "SELECT r.precio "
               + "FROM viajes v "
               + "INNER JOIN rutas r ON r.id_ruta = v.id_ruta "
               + "WHERE v.id_viaje = ? "
               + "AND v.estado = 'PROGRAMADO'";

    try (Connection cn = conexion.conectar()) {

        if (cn == null) {
            return;
        }

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idViaje);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    precioActual = rs.getBigDecimal("precio");

                    lblPrecio.setText(
                        "TOTAL: $" + precioActual.toPlainString()
                    );

                } else {

                    precioActual = BigDecimal.ZERO;
                    lblPrecio.setText("TOTAL: $0.00");

                }
            }
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al consultar el precio: " + e.getMessage()
        );
    }
}


private void registrarVenta() {

    // Verificar que exista un usuario autenticado
    if (idUsuarioActual <= 0) {
        JOptionPane.showMessageDialog(
            this,
            "Debes iniciar sesión para vender boletos."
        );
        return;
    }

    // Obtener datos del formulario
    String nombrePasajero = txtPasajero.getText().trim();

    String horario = (String) cmbHorario.getSelectedItem();
    String asiento = (String) cmbAsiento.getSelectedItem();
    String destino = (String) cmbDestino.getSelectedItem();

    if (nombrePasajero.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Ingrese el nombre del pasajero."
        );
        return;
    }

    if (horario == null || !viajesPorHorario.containsKey(horario)) {
        JOptionPane.showMessageDialog(
            this,
            "Seleccione un horario válido."
        );
        return;
    }

    if (asiento == null || !asientosPorNumero.containsKey(asiento)) {
        JOptionPane.showMessageDialog(
            this,
            "Seleccione un asiento disponible."
        );
        return;
    }

    int idViaje = viajesPorHorario.get(horario);
    int idAsiento = asientosPorNumero.get(asiento);

    Connection cn = null;

    try {

        cn = conexion.conectar();

        if (cn == null) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudo conectar con MariaDB."
            );
            return;
        }

        // Iniciar transacción
        cn.setAutoCommit(false);

        int idAutobus;
        BigDecimal precio;

        // 1. Obtener autobús y precio del viaje
        String sqlViaje =
            "SELECT v.id_autobus, r.precio "
          + "FROM viajes v "
          + "INNER JOIN rutas r ON r.id_ruta = v.id_ruta "
          + "WHERE v.id_viaje = ? "
          + "AND v.estado = 'PROGRAMADO' "
          + "FOR UPDATE";

        try (PreparedStatement ps = cn.prepareStatement(sqlViaje)) {

            ps.setInt(1, idViaje);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                        "El viaje ya no está disponible."
                    );
                }

                idAutobus = rs.getInt("id_autobus");
                precio = rs.getBigDecimal("precio");
            }
        }

        // 2. Verificar que el asiento pertenezca al autobús
        String sqlAsiento =
            "SELECT id_asiento FROM asientos "
          + "WHERE id_asiento = ? AND id_autobus = ?";

        try (PreparedStatement ps = cn.prepareStatement(sqlAsiento)) {

            ps.setInt(1, idAsiento);
            ps.setInt(2, idAutobus);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new SQLException(
                        "El asiento no pertenece a este autobús."
                    );
                }
            }
        }

        // 3. Comprobar que el asiento siga disponible
        String sqlOcupado =
            "SELECT COUNT(*) FROM boletos "
          + "WHERE id_viaje = ? "
          + "AND id_asiento = ? "
          + "AND estado IN ('RESERVADO', 'VENDIDO')";

        try (PreparedStatement ps = cn.prepareStatement(sqlOcupado)) {

            ps.setInt(1, idViaje);
            ps.setInt(2, idAsiento);

            try (ResultSet rs = ps.executeQuery()) {

                rs.next();

                if (rs.getInt(1) > 0) {
                    throw new SQLException(
                        "Este asiento ya fue ocupado."
                    );
                }
            }
        }

        // 4. Registrar pasajero
        int idPasajero;

        String sqlPasajero =
            "INSERT INTO pasajeros (nombre) VALUES (?)";

        try (PreparedStatement ps = cn.prepareStatement(
                sqlPasajero,
                Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, nombrePasajero);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (!rs.next()) {
                    throw new SQLException(
                        "No se pudo registrar el pasajero."
                    );
                }

                idPasajero = rs.getInt(1);
            }
        }

        // 5. Registrar venta
        int idVenta;

        String sqlVenta =
            "INSERT INTO ventas (id_usuario, total, estado) "
          + "VALUES (?, ?, 'PAGADA')";

        try (PreparedStatement ps = cn.prepareStatement(
                sqlVenta,
                Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idUsuarioActual);
            ps.setBigDecimal(2, precio);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (!rs.next()) {
                    throw new SQLException(
                        "No se pudo registrar la venta."
                    );
                }

                idVenta = rs.getInt(1);
            }
        }

        // 6. Registrar boleto
        String sqlBoleto =
            "INSERT INTO boletos "
          + "(id_venta, id_pasajero, id_viaje, "
          + "id_autobus, id_asiento, precio, estado) "
          + "VALUES (?, ?, ?, ?, ?, ?, 'VENDIDO')";

        try (PreparedStatement ps = cn.prepareStatement(sqlBoleto)) {

            ps.setInt(1, idVenta);
            ps.setInt(2, idPasajero);
            ps.setInt(3, idViaje);
            ps.setInt(4, idAutobus);
            ps.setInt(5, idAsiento);
            ps.setBigDecimal(6, precio);

            ps.executeUpdate();
        }

        // Confirmar todos los registros
      
      cn.commit();

// Abrir ventana del boleto
Ticket ventanaTicket = new Ticket(
    idVenta,
    nombrePasajero,
    destino,
    horario,
    asiento,
    precio
);

ventanaTicket.setVisible(true);

// Limpiar formulario
txtPasajero.setText("");

cargarAsientos();

lblPrecio.setText("TOTAL: $0.00");

        // Limpiar formulario y actualizar asientos
        txtPasajero.setText("");

        cargarAsientos();

        lblPrecio.setText("TOTAL: $0.00");

    } catch (Exception e) {

        if (cn != null) {
            try {
                cn.rollback();
            } catch (SQLException ex) {
                e.addSuppressed(ex);
            }
        }

        JOptionPane.showMessageDialog(
            this,
            "Error al registrar la venta: " + e.getMessage()
        );

    } finally {

        if (cn != null) {
            try {
                cn.setAutoCommit(true);
                cn.close();
            } catch (SQLException e) {
                System.out.println(
                    "Error al cerrar conexión: " + e.getMessage()
                );
            }
        }
    }
}



   
private void cargarHorarios() {

    cmbHorario.removeAllItems();
    cmbHorario.addItem("SELECCIONAR HORARIO");

    viajesPorHorario.clear();

    String destino = (String) cmbDestino.getSelectedItem();

    if (destino == null ||
        destino.equals("SELECCIONAR DESTINO")) {
        return;
    }

    String sql = "SELECT v.id_viaje, v.fecha_salida, "
           + "v.id_autobus "
           + "FROM viajes v "
           + "INNER JOIN rutas r ON v.id_ruta = r.id_ruta "
           + "WHERE r.destino = ? "
           + "AND r.origen = 'Cuautla' "
           + "AND v.estado = 'PROGRAMADO' "
           + "ORDER BY v.fecha_salida ASC";

    try (Connection cn = conexion.conectar()) {

        if (cn == null) {
            return;
        }

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, destino);

            try (ResultSet rs = ps.executeQuery()) {

                int contador = 0;

                while (rs.next()) {

                    int idViaje = rs.getInt("id_viaje");

                    Timestamp fecha =
                        rs.getTimestamp("fecha_salida");

                    int autobus = rs.getInt("id_autobus");

                    String fechaTexto;

                    if (fecha != null) {
                        fechaTexto = new SimpleDateFormat(
                            "dd/MM/yyyy HH:mm"
                        ).format(fecha);
                    } else {
                        fechaTexto = "FECHA NO DISPONIBLE";
                    }

                    String horario = fechaTexto
                            + " - Autobus " + autobus;

                    cmbHorario.addItem(horario);

                    viajesPorHorario.put(
                        horario, idViaje
                    );

                    contador++;
                }

                if (contador == 0) {

                    cmbHorario.addItem(
                        "NO HAY HORARIOS DISPONIBLES"
                    );

                }
            }
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al cargar horarios: " + e.getMessage()
        );
    }
}


private void cargarAsientos() {

    cmbAsiento.removeAllItems();
    cmbAsiento.addItem("SELECCIONAR ASIENTO");

    asientosPorNumero.clear();

    String horario = (String) cmbHorario.getSelectedItem();

    if (horario == null || !viajesPorHorario.containsKey(horario)) {
        return;
    }

    int idViaje = viajesPorHorario.get(horario);

    String sql = "SELECT a.id_asiento, a.numero "
               + "FROM viajes v "
               + "INNER JOIN asientos a ON a.id_autobus = v.id_autobus "
               + "WHERE v.id_viaje = ? "
               + "AND NOT EXISTS ( "
               + "    SELECT 1 FROM boletos b "
               + "    WHERE b.id_viaje = v.id_viaje "
               + "    AND b.id_asiento = a.id_asiento "
               + "    AND b.estado IN ('RESERVADO', 'VENDIDO') "
               + ") "
               + "ORDER BY a.numero";

    try (Connection cn = conexion.conectar()) {

        if (cn == null) {
            return;
        }

        try (PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idViaje);

            try (ResultSet rs = ps.executeQuery()) {

                int contador = 0;

                while (rs.next()) {

                    int idAsiento = rs.getInt("id_asiento");
                    int numero = rs.getInt("numero");

                    String asiento = "Asiento " + numero;

                    cmbAsiento.addItem(asiento);

                    asientosPorNumero.put(asiento, idAsiento);

                    contador++;
                }

                if (contador == 0) {
                    cmbAsiento.addItem("NO HAY ASIENTOS DISPONIBLES");
                }
            }
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al cargar asientos: " + e.getMessage()
        );
    }
}


   
   
private void cargarDestinos() {

    cmbDestino.removeAllItems();
    cmbDestino.addItem("SELECCIONAR DESTINO");

   String sql = "SELECT DISTINCT destino FROM rutas "
           + "WHERE estado = 'ACTIVA' "
           + "AND origen = 'Cuautla' "
           + "ORDER BY destino";

    try (Connection cn = conexion.conectar()) {

        if (cn == null) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudo conectar con MySQL"
            );
            return;
        }

        try (PreparedStatement ps =
                cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                cmbDestino.addItem(
                    rs.getString("destino")
                );
            }
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al cargar destinos: "
            + e.getMessage()
        );
    }
}


        
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblDestino = new javax.swing.JLabel();
        cmbDestino = new javax.swing.JComboBox<>();
        lblHorario = new javax.swing.JLabel();
        cmbHorario = new javax.swing.JComboBox<>();
        lblPasajero = new javax.swing.JLabel();
        txtPasajero = new javax.swing.JTextField();
        lblAsiento = new javax.swing.JLabel();
        cmbAsiento = new javax.swing.JComboBox<>();
        lblPrecio = new javax.swing.JLabel();
        btnVender = new javax.swing.JButton();
        btnHistorial = new javax.swing.JButton();
        lblOrigen = new javax.swing.JLabel();
        btnNuevoHorario = new javax.swing.JButton();
        btnCancelarBoleto = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("BOLETOS SUR");
        setResizable(false);

        lblTitulo.setText("AUTOBUSES SUR");

        lblDestino.setText("DESTINO:");

        cmbDestino.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECCIONAR DESTINO" }));
        cmbDestino.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbDestinoActionPerformed(evt);
            }
        });

        lblHorario.setText("HORARIO");

        cmbHorario.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECCIONAR HORARIO" }));
        cmbHorario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbHorarioActionPerformed(evt);
            }
        });

        lblPasajero.setText("NOMBRE DEL PASAJERO");

        txtPasajero.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtPasajeroActionPerformed(evt);
            }
        });

        lblAsiento.setText("ASIENTO");

        cmbAsiento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "SELECCIONAR ASIENTO" }));

        lblPrecio.setText("TOTAL: $0.0");

        btnVender.setText("COMPRAR BOLETO");

        btnHistorial.setText("HISTORIAL DE VENTA");

        lblOrigen.setText("ORIGEN: CUAUTLA");

        btnNuevoHorario.setText("NUEVO HORARIO");

        btnCancelarBoleto.setText("CANCELAR BOLETO");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 421, Short.MAX_VALUE)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 629, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(86, 86, 86)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 73, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblHorario, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmbHorario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPasajero)
                            .addComponent(lblAsiento)
                            .addComponent(cmbAsiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, 209, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblPrecio)
                            .addComponent(cmbDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblOrigen)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(143, 143, 143)
                        .addComponent(btnVender)
                        .addGap(69, 69, 69)
                        .addComponent(btnNuevoHorario)
                        .addGap(54, 54, 54)
                        .addComponent(btnHistorial)
                        .addGap(52, 52, 52)
                        .addComponent(btnCancelarBoleto, javax.swing.GroupLayout.PREFERRED_SIZE, 142, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(73, 73, 73)
                .addComponent(lblOrigen)
                .addGap(18, 18, 18)
                .addComponent(lblDestino, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(cmbDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblHorario)
                .addGap(18, 18, 18)
                .addComponent(cmbHorario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblPasajero)
                .addGap(18, 18, 18)
                .addComponent(txtPasajero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblAsiento)
                .addGap(18, 18, 18)
                .addComponent(cmbAsiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblPrecio)
                .addGap(91, 91, 91)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnVender)
                    .addComponent(btnNuevoHorario)
                    .addComponent(btnHistorial)
                    .addComponent(btnCancelarBoleto))
                .addContainerGap(182, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cmbDestinoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbDestinoActionPerformed
         cargarHorarios();
    }//GEN-LAST:event_cmbDestinoActionPerformed

    private void txtPasajeroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtPasajeroActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtPasajeroActionPerformed

    private void cmbHorarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbHorarioActionPerformed
        cargarAsientos();

    }//GEN-LAST:event_cmbHorarioActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
      
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(VentaBoletos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(VentaBoletos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(VentaBoletos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(VentaBoletos.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

       
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new VentaBoletos().setVisible(true);
            }
        });
    }
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelarBoleto;
    private javax.swing.JButton btnHistorial;
    private javax.swing.JButton btnNuevoHorario;
    private javax.swing.JButton btnVender;
    private javax.swing.JComboBox<String> cmbAsiento;
    private javax.swing.JComboBox<String> cmbDestino;
    private javax.swing.JComboBox<String> cmbHorario;
    private javax.swing.JLabel lblAsiento;
    private javax.swing.JLabel lblDestino;
    private javax.swing.JLabel lblHorario;
    private javax.swing.JLabel lblOrigen;
    private javax.swing.JLabel lblPasajero;
    private javax.swing.JLabel lblPrecio;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTextField txtPasajero;
    // End of variables declaration//GEN-END:variables
}
