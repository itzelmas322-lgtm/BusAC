/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;
import conexion.conexion;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


public class NuevoHorario extends javax.swing.JFrame {
    private Map<String, Integer> rutasPorDestino = new HashMap<>();
private Map<String, Integer> autobusesPorNombre = new HashMap<>();
private Map<String, Integer> conductoresPorNombre = new HashMap<>();

   
public NuevoHorario() {
    this("");
}

public NuevoHorario(String rol) {
    initComponents();

    setLocationRelativeTo(null);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    if (!"ADMINISTRADOR".equals(rol)) {
        JOptionPane.showMessageDialog(
            this,
            "Solo el administrador puede programar horarios."
        );
        dispose();
        return;
    }

    cargarDestinos();
    cargarAutobuses();
    cargarConductores();

    
    btnCancelar.addActionListener(e -> dispose());
    btnRegresar.addActionListener(e -> {
    this.dispose();
});
    btnGuardar.addActionListener(e -> guardarHorario());
}


private void guardarHorario() {

    // Obtener los datos seleccionados
    String destino = (String) cmbDestino.getSelectedItem();
    String autobus = (String) cmbAutobus.getSelectedItem();
    String conductor = (String) cmbConductor.getSelectedItem();

    if (destino == null || autobus == null || conductor == null) {
        JOptionPane.showMessageDialog(
            this,
            "Selecciona un destino, autobús y conductor."
        );
        return;
    }

    // Obtener los ID correspondientes
    Integer idRuta = rutasPorDestino.get(destino);
    Integer idAutobus = autobusesPorNombre.get(autobus);
    Integer idConductor = conductoresPorNombre.get(conductor);

    if (idRuta == null || idAutobus == null || idConductor == null) {
        JOptionPane.showMessageDialog(
            this,
            "No se pudieron identificar los datos seleccionados."
        );
        return;
    }

    try {

        // Formato de fecha y hora
        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        LocalDateTime salida = LocalDateTime.parse(
                txtFechaSalida.getText().trim() + " "
                + txtHoraSalida.getText().trim(),
                formato
        );

        LocalDateTime llegada = LocalDateTime.parse(
                txtFechaLlegada.getText().trim() + " "
                + txtHoraLlegada.getText().trim(),
                formato
        );

        // Validar que la salida sea futura
        if (!salida.isAfter(LocalDateTime.now())) {
            JOptionPane.showMessageDialog(
                this,
                "La fecha y hora de salida deben ser futuras."
            );
            return;
        }

        // Validar que la llegada sea posterior a la salida
        if (!llegada.isAfter(salida)) {
            JOptionPane.showMessageDialog(
                this,
                "La llegada debe ser posterior a la salida."
            );
            return;
        }

        try (Connection con = conexion.conectar()) {

            // Verificar que el autobús tenga asientos registrados
            String sqlAsientos =
                    "SELECT COUNT(*) FROM asientos WHERE id_autobus = ?";

            try (PreparedStatement ps = con.prepareStatement(sqlAsientos)) {

                ps.setInt(1, idAutobus);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next() && rs.getInt(1) == 0) {
                        JOptionPane.showMessageDialog(
                            this,
                            "Este autobús no tiene asientos registrados."
                        );
                        return;
                    }
                }
            }

            // Verificar disponibilidad del autobús y conductor
            String sqlDisponibilidad =
                    "SELECT COUNT(*) FROM viajes "
                    + "WHERE estado IN ('PROGRAMADO','EN_CURSO') "
                    + "AND (id_autobus = ? OR id_conductor = ?) "
                    + "AND fecha_salida < ? "
                    + "AND fecha_llegada > ?";

            try (PreparedStatement ps =
                    con.prepareStatement(sqlDisponibilidad)) {

                ps.setInt(1, idAutobus);
                ps.setInt(2, idConductor);
                ps.setTimestamp(3, Timestamp.valueOf(llegada));
                ps.setTimestamp(4, Timestamp.valueOf(salida));

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next() && rs.getInt(1) > 0) {
                        JOptionPane.showMessageDialog(
                            this,
                            "El autobús o el conductor ya tienen "
                            + "un viaje programado en ese horario."
                        );
                        return;
                    }
                }
            }

            // Registrar el nuevo viaje
            String sqlInsertar =
                    "INSERT INTO viajes "
                    + "(id_ruta, id_autobus, id_conductor, "
                    + "fecha_salida, fecha_llegada, estado) "
                    + "VALUES (?, ?, ?, ?, ?, 'PROGRAMADO')";

            try (PreparedStatement ps =
                    con.prepareStatement(
                        sqlInsertar,
                        Statement.RETURN_GENERATED_KEYS
                    )) {

                ps.setInt(1, idRuta);
                ps.setInt(2, idAutobus);
                ps.setInt(3, idConductor);
                ps.setTimestamp(4, Timestamp.valueOf(salida));
                ps.setTimestamp(5, Timestamp.valueOf(llegada));

                ps.executeUpdate();

                int idViaje = -1;

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        idViaje = rs.getInt(1);
                    }
                }

                JOptionPane.showMessageDialog(
                    this,
                    "¡HORARIO REGISTRADO CORRECTAMENTE!\n"
                    + "Número de viaje: " + idViaje + "\n"
                    + "Origen: CUAUTLA\n"
                    + "Destino: " + destino + "\n"
                    + "Autobús: " + autobus + "\n"
                    + "Conductor: " + conductor
                );

                // Limpiar campos de captura
                txtFechaSalida.setText("");
                txtHoraSalida.setText("");
                txtFechaLlegada.setText("");
                txtHoraLlegada.setText("");

                cmbDestino.setSelectedIndex(0);
                cmbAutobus.setSelectedIndex(0);
                cmbConductor.setSelectedIndex(0);
            }
        }

    } catch (DateTimeParseException e) {

        JOptionPane.showMessageDialog(
            this,
            "Formato incorrecto.\n"
            + "Fecha: yyyy-MM-dd\n"
            + "Hora: HH:mm\n"
            + "Ejemplo: 2026-12-02 y 08:00"
        );

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al guardar el horario: " + e.getMessage()
        );
    }
}



private void cargarDestinos() {

    String sql = "SELECT id_ruta, destino FROM rutas "
            + "WHERE origen = 'Cuautla' "
            + "AND estado = 'ACTIVA' "
            + "ORDER BY destino";

    try (Connection con = conexion.conectar();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        cmbDestino.removeAllItems();
        rutasPorDestino.clear();

        while (rs.next()) {

            int id = rs.getInt("id_ruta");
            String destino = rs.getString("destino");

            cmbDestino.addItem(destino);
            rutasPorDestino.put(destino, id);
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al cargar destinos: " + e.getMessage()
        );
    }
}

private void cargarAutobuses() {

    String sql = "SELECT id_autobus, numero_economico, modelo, capacidad "
            + "FROM autobuses "
            + "WHERE estado = 'DISPONIBLE' "
            + "ORDER BY numero_economico";

    try (Connection con = conexion.conectar();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        cmbAutobus.removeAllItems();
        autobusesPorNombre.clear();

        while (rs.next()) {

            int id = rs.getInt("id_autobus");

            String nombre = rs.getString("numero_economico")
                    + " - " + rs.getString("modelo")
                    + " (" + rs.getInt("capacidad") + " asientos)";

            cmbAutobus.addItem(nombre);
            autobusesPorNombre.put(nombre, id);
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al cargar autobuses: " + e.getMessage()
        );
    }
}

private void cargarConductores() {

    String sql = "SELECT id_conductor, nombre "
            + "FROM conductores "
            + "WHERE estado = 'DISPONIBLE' "
            + "ORDER BY nombre";

    try (Connection con = conexion.conectar();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        cmbConductor.removeAllItems();
        conductoresPorNombre.clear();

        while (rs.next()) {

            int id = rs.getInt("id_conductor");

            String nombre = id + " - " + rs.getString("nombre");

            cmbConductor.addItem(nombre);
            conductoresPorNombre.put(nombre, id);
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al cargar conductores: " + e.getMessage()
        );
    }
}

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblOrigen = new javax.swing.JLabel();
        lblDestino = new javax.swing.JLabel();
        cmbDestino = new javax.swing.JComboBox<>();
        lblAutobus = new javax.swing.JLabel();
        cmbAutobus = new javax.swing.JComboBox<>();
        lblConductor = new javax.swing.JLabel();
        cmbConductor = new javax.swing.JComboBox<>();
        lblFechaSalida = new javax.swing.JLabel();
        txtFechaSalida = new javax.swing.JTextField();
        lblHoraSalida = new javax.swing.JLabel();
        txtHoraSalida = new javax.swing.JTextField();
        lblFechaLlegada = new javax.swing.JLabel();
        txtFechaLlegada = new javax.swing.JTextField();
        lblHoraLlegada = new javax.swing.JLabel();
        txtHoraLlegada = new javax.swing.JTextField();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        btnRegresar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitulo.setText("PROGRAMAR NUEVO HORARIO");

        lblOrigen.setText("ORIGEN: CUAUTLA");

        lblDestino.setText("DESTINO:");

        cmbDestino.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblAutobus.setText("AUTOBUS: ");

        cmbAutobus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblConductor.setText("CONDUCTOR: ");

        cmbConductor.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblFechaSalida.setText("FECHA DE SALIDA: ");

        lblHoraSalida.setText("HORA DE SALIDA: ");

        lblFechaLlegada.setText("FECHA DE LLEGADA:");

        lblHoraLlegada.setText("HORA DE LLEGADA: ");

        btnGuardar.setText("GUARDAR HORARIO");

        btnCancelar.setText("CANCELAR");

        btnRegresar.setText("REGRESAR AL MENU");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtFechaSalida, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblDestino)
                                    .addComponent(cmbDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(cmbConductor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblConductor)
                                    .addComponent(cmbAutobus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblOrigen)
                                    .addComponent(lblAutobus))
                                .addGap(359, 359, 359)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtFechaLlegada, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblHoraSalida)
                                    .addComponent(txtHoraSalida, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblFechaLlegada, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblHoraLlegada)
                                    .addComponent(txtHoraLlegada, javax.swing.GroupLayout.PREFERRED_SIZE, 164, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(lblFechaSalida)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(101, 101, 101)
                        .addComponent(btnGuardar)
                        .addGap(217, 217, 217)
                        .addComponent(btnRegresar))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(325, 325, 325)
                        .addComponent(btnCancelar))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(252, 252, 252)
                        .addComponent(lblTitulo)))
                .addContainerGap(301, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblTitulo)
                .addGap(32, 32, 32)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblOrigen)
                    .addComponent(lblHoraSalida))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDestino)
                    .addComponent(txtHoraSalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbDestino, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblFechaLlegada))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAutobus)
                    .addComponent(txtFechaLlegada, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(lblHoraLlegada)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbAutobus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtHoraLlegada, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(11, 11, 11)
                .addComponent(lblConductor)
                .addGap(18, 18, 18)
                .addComponent(cmbConductor, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblFechaSalida)
                .addGap(18, 18, 18)
                .addComponent(txtFechaSalida, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(86, 86, 86)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar)
                    .addComponent(btnRegresar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 39, Short.MAX_VALUE)
                .addComponent(btnCancelar)
                .addGap(81, 81, 81))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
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
            java.util.logging.Logger.getLogger(NuevoHorario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(NuevoHorario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(NuevoHorario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(NuevoHorario.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new NuevoHorario().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JComboBox<String> cmbAutobus;
    private javax.swing.JComboBox<String> cmbConductor;
    private javax.swing.JComboBox<String> cmbDestino;
    private javax.swing.JLabel lblAutobus;
    private javax.swing.JLabel lblConductor;
    private javax.swing.JLabel lblDestino;
    private javax.swing.JLabel lblFechaLlegada;
    private javax.swing.JLabel lblFechaSalida;
    private javax.swing.JLabel lblHoraLlegada;
    private javax.swing.JLabel lblHoraSalida;
    private javax.swing.JLabel lblOrigen;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTextField txtFechaLlegada;
    private javax.swing.JTextField txtFechaSalida;
    private javax.swing.JTextField txtHoraLlegada;
    private javax.swing.JTextField txtHoraSalida;
    // End of variables declaration//GEN-END:variables
}
