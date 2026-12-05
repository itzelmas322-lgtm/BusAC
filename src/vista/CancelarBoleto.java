/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;
import conexion.conexion;
import java.sql.*;
import javax.swing.JOptionPane;




public class CancelarBoleto extends javax.swing.JFrame {
    private int folioEncontrado = -1;
private boolean tieneBoletosActivos = false;
    

   
  public CancelarBoleto() {
    this("");
}

public CancelarBoleto(String rol) {

    initComponents();

    setTitle("CANCELACIÓN DE BOLETOS");
    setLocationRelativeTo(null);
    setDefaultCloseOperation(DISPOSE_ON_CLOSE);

    txtInformacion.setEditable(false);

    btnCancelarBoleto.setEnabled(false);

    if (!"ADMINISTRADOR".equals(rol)) {

        JOptionPane.showMessageDialog(
            this,
            "Solo el administrador puede cancelar boletos."
        );

        dispose();
        return;
    }

    btnBuscar.addActionListener(e -> buscarBoleto());

    btnCancelarBoleto.addActionListener(e -> cancelarBoleto());

    btnRegresar.addActionListener(e -> dispose());

    txtFolio.addActionListener(e -> buscarBoleto());
}


private void buscarBoleto() {

    folioEncontrado = -1;
    tieneBoletosActivos = false;

    btnCancelarBoleto.setEnabled(false);
    txtInformacion.setText("");

    String textoFolio = txtFolio.getText().trim();

    if (textoFolio.isEmpty()) {
        JOptionPane.showMessageDialog(
            this,
            "Ingresa el número de folio."
        );
        return;
    }

    int folio;

    try {
        folio = Integer.parseInt(textoFolio);

        if (folio <= 0) {
            throw new NumberFormatException();
        }

    } catch (NumberFormatException e) {

        JOptionPane.showMessageDialog(
            this,
            "El folio debe ser un número válido."
        );
        return;
    }

    String sql =
        "SELECT bo.id_boleto, bo.estado AS estado_boleto, "
        + "pa.nombre AS pasajero, "
        + "ru.origen, ru.destino, "
        + "DATE_FORMAT(vi.fecha_salida, '%d/%m/%Y') AS fecha_viaje, "
        + "TIME_FORMAT(vi.fecha_salida, '%H:%i') AS hora_salida, "
        + "ase.numero AS asiento, "
        + "bo.precio, "
        + "ve.estado AS estado_venta "
        + "FROM boletos bo "
        + "INNER JOIN ventas ve ON bo.id_venta = ve.id_venta "
        + "INNER JOIN pasajeros pa ON bo.id_pasajero = pa.id_pasajero "
        + "INNER JOIN viajes vi ON bo.id_viaje = vi.id_viaje "
        + "INNER JOIN rutas ru ON vi.id_ruta = ru.id_ruta "
        + "INNER JOIN asientos ase ON bo.id_asiento = ase.id_asiento "
        + "WHERE ve.id_venta = ? "
        + "ORDER BY bo.id_boleto";

    try (Connection con = conexion.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, folio);

        try (ResultSet rs = ps.executeQuery()) {

            StringBuilder informacion = new StringBuilder();

            boolean encontrado = false;

            while (rs.next()) {

                encontrado = true;

                String estadoBoleto = rs.getString("estado_boleto");

                if ("VENDIDO".equals(estadoBoleto)
                        || "RESERVADO".equals(estadoBoleto)) {

                    tieneBoletosActivos = true;
                }

                if (informacion.length() == 0) {

                    informacion.append(
                        "FOLIO DE VENTA: "
                    ).append(folio).append("\n");

                    informacion.append(
                        "ESTADO DE VENTA: "
                    ).append(rs.getString("estado_venta")).append("\n");

                    informacion.append(
                        "================================\n\n"
                    );
                }

                informacion.append("BOLETO ID: ")
                    .append(rs.getInt("id_boleto")).append("\n");

                informacion.append("PASAJERO: ")
                    .append(rs.getString("pasajero")).append("\n");

                informacion.append("ORIGEN: ")
                    .append(rs.getString("origen")).append("\n");

                informacion.append("DESTINO: ")
                    .append(rs.getString("destino")).append("\n");

                informacion.append("FECHA: ")
                    .append(rs.getString("fecha_viaje")).append("\n");

                informacion.append("HORA: ")
                    .append(rs.getString("hora_salida")).append("\n");

                informacion.append("ASIENTO: ")
                    .append(rs.getInt("asiento")).append("\n");

                informacion.append("PRECIO: $")
                    .append(rs.getBigDecimal("precio")).append(" MXN\n");

                informacion.append("ESTADO DEL BOLETO: ")
                    .append(estadoBoleto).append("\n");

                informacion.append(
                    "--------------------------------\n\n"
                );
            }

            if (encontrado) {

                folioEncontrado = folio;

                txtInformacion.setText(informacion.toString());
                txtInformacion.setCaretPosition(0);

                btnCancelarBoleto.setEnabled(tieneBoletosActivos);

                if (!tieneBoletosActivos) {

                    JOptionPane.showMessageDialog(
                        this,
                        "Este folio ya no tiene boletos activos."
                    );
                }

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "No se encontró ningún boleto con ese folio."
                );
            }
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al buscar el boleto: " + e.getMessage()
        );
    }
}


private void cancelarBoleto() {

    if (folioEncontrado <= 0 || !tieneBoletosActivos) {

        JOptionPane.showMessageDialog(
            this,
            "Primero debes buscar un boleto activo."
        );

        return;
    }

    int confirmacion = JOptionPane.showConfirmDialog(
        this,
        "¿Estás seguro de cancelar los boletos del folio "
        + folioEncontrado + "?\n\n"
        + "Esta operación liberará sus asientos.",
        "CONFIRMAR CANCELACIÓN",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE
    );

    if (confirmacion != JOptionPane.YES_OPTION) {
        return;
    }

    String sqlCancelar =
        "UPDATE boletos SET estado = 'CANCELADO' "
        + "WHERE id_venta = ? "
        + "AND estado IN ('VENDIDO', 'RESERVADO')";

    String sqlContar =
        "SELECT COUNT(*) FROM boletos "
        + "WHERE id_venta = ? "
        + "AND estado IN ('VENDIDO', 'RESERVADO')";

    String sqlVenta =
        "UPDATE ventas SET estado = 'CANCELADA' "
        + "WHERE id_venta = ?";

    try (Connection con = conexion.conectar()) {

        con.setAutoCommit(false);

        try {

            // Verificar que exista la venta
            boolean ventaExiste = false;

            String sqlVerificar =
                "SELECT id_venta FROM ventas "
                + "WHERE id_venta = ? FOR UPDATE";

            try (PreparedStatement ps =
                    con.prepareStatement(sqlVerificar)) {

                ps.setInt(1, folioEncontrado);

                try (ResultSet rs = ps.executeQuery()) {

                    ventaExiste = rs.next();
                }
            }

            if (!ventaExiste) {

                con.rollback();

                JOptionPane.showMessageDialog(
                    this,
                    "La venta ya no existe."
                );

                return;
            }

            // Cancelar los boletos activos
            int boletosCancelados;

            try (PreparedStatement ps =
                    con.prepareStatement(sqlCancelar)) {

                ps.setInt(1, folioEncontrado);

                boletosCancelados = ps.executeUpdate();
            }

            if (boletosCancelados == 0) {

                con.rollback();

                JOptionPane.showMessageDialog(
                    this,
                    "No se encontraron boletos activos para cancelar."
                );

                buscarBoleto();
                return;
            }

            // Comprobar si quedan boletos activos
            int boletosActivos = 0;

            try (PreparedStatement ps =
                    con.prepareStatement(sqlContar)) {

                ps.setInt(1, folioEncontrado);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        boletosActivos = rs.getInt(1);
                    }
                }
            }

            // Si todos los boletos están cancelados,
            // actualizar el estado de la venta
            if (boletosActivos == 0) {

                try (PreparedStatement ps =
                        con.prepareStatement(sqlVenta)) {

                    ps.setInt(1, folioEncontrado);
                    ps.executeUpdate();
                }
            }

            con.commit();

            JOptionPane.showMessageDialog(
                this,
                "¡CANCELACIÓN REALIZADA CORRECTAMENTE!\n\n"
                + "Folio: " + folioEncontrado + "\n"
                + "Boletos cancelados: " + boletosCancelados
            );

            // Actualizar la información en pantalla
            buscarBoleto();

        } catch (SQLException e) {

            con.rollback();
            throw e;
        }

    } catch (SQLException e) {

        JOptionPane.showMessageDialog(
            this,
            "Error al cancelar el boleto: " + e.getMessage()
        );
    }
}

    
    
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblFolio = new javax.swing.JLabel();
        txtFolio = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        btnCancelarBoleto = new javax.swing.JButton();
        btnRegresar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtInformacion = new javax.swing.JTextArea();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTitulo.setText("CANCELACION DE BOLETO");

        lblFolio.setText("NUMERO DE FOLIO:");

        btnBuscar.setText("BUSCAR");

        btnCancelarBoleto.setText("CONFIRMAR CANCELACION");

        btnRegresar.setText("REGRESAR AL MENU");

        txtInformacion.setColumns(20);
        txtInformacion.setRows(5);
        jScrollPane1.setViewportView(txtInformacion);

        jScrollPane2.setViewportView(jScrollPane1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 370, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTitulo)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(txtFolio, javax.swing.GroupLayout.PREFERRED_SIZE, 261, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(96, 96, 96))
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(btnBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnCancelarBoleto)
                                    .addGap(42, 42, 42)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblFolio)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                        .addComponent(btnRegresar)
                        .addContainerGap(336, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(123, 123, 123)
                .addComponent(lblTitulo)
                .addGap(31, 31, 31)
                .addComponent(lblFolio)
                .addGap(31, 31, 31)
                .addComponent(txtFolio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBuscar)
                    .addComponent(btnCancelarBoleto)
                    .addComponent(btnRegresar))
                .addContainerGap(213, Short.MAX_VALUE))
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
            java.util.logging.Logger.getLogger(CancelarBoleto.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CancelarBoleto.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CancelarBoleto.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CancelarBoleto.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CancelarBoleto().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCancelarBoleto;
    private javax.swing.JButton btnRegresar;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblFolio;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTextField txtFolio;
    private javax.swing.JTextArea txtInformacion;
    // End of variables declaration//GEN-END:variables
}
