/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package vista;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.print.PrinterException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;

public class Ticket extends JFrame {

    private JTextArea areaTicket;

    public Ticket(
            int idVenta,
            String pasajero,
            String destino,
            String horario,
            String asiento,
            BigDecimal precio) {

        setTitle("BOLETO - TRANSPORTES ADAN & CINDY");
        setSize(430, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        // Área donde se mostrará el boleto
        areaTicket = new JTextArea();
        areaTicket.setEditable(false);
        areaTicket.setFont(
            new Font("Monospaced", Font.PLAIN, 13)
        );

        areaTicket.setMargin(new java.awt.Insets(15, 15, 15, 15));

        // Fecha y hora de venta
        String fechaVenta = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
        );

        // Construcción del boleto
        StringBuilder ticket = new StringBuilder();

        ticket.append("================================\n");
        ticket.append("     TRANSPORTES ADAN & CINDY\n");
        ticket.append("          BOLETO DE AUTOBUS\n");
        ticket.append("================================\n\n");

        ticket.append("FOLIO DE VENTA: ").append(idVenta).append("\n");
        ticket.append("FECHA DE VENTA: ").append(fechaVenta).append("\n\n");

        ticket.append("--------------------------------\n");
        ticket.append("       INFORMACION DEL VIAJE\n");
        ticket.append("--------------------------------\n\n");

        // Origen y destino
        ticket.append("ORIGEN: CUAUTLA\n");
        ticket.append("DESTINO: ").append(destino).append("\n");

        ticket.append("HORARIO: ").append(horario).append("\n");
        ticket.append("ASIENTO: ").append(asiento).append("\n\n");

        ticket.append("--------------------------------\n");
        ticket.append("       DATOS DEL PASAJERO\n");
        ticket.append("--------------------------------\n\n");

        ticket.append("PASAJERO: ").append(pasajero).append("\n\n");

        ticket.append("--------------------------------\n");
        ticket.append("         INFORMACION DE PAGO\n");
        ticket.append("--------------------------------\n\n");

        ticket.append("TOTAL PAGADO: $").append(
            precio.toPlainString()
        ).append(" MXN\n\n");

        ticket.append("================================\n");
        ticket.append("  PRESENTE ESTE BOLETO AL ABORDAR\n");
        ticket.append("================================\n\n");

        ticket.append("   GRACIAS POR VIAJAR CON NOSOTROS\n");
        ticket.append("             ¡BUEN VIAJE!\n\n");

        ticket.append("================================\n");
        ticket.append("       TRANSPORTES ADAN & CINDY\n");
        ticket.append("================================\n");

        areaTicket.setText(ticket.toString());
        areaTicket.setCaretPosition(0);

        // Agregar el área de texto a la ventana
        add(new JScrollPane(areaTicket), BorderLayout.CENTER);

        // Botones
        JButton btnImprimir = new JButton("IMPRIMIR BOLETO");
        JButton btnCerrar = new JButton("CERRAR");

        JPanel panelBotones = new JPanel(
            new GridLayout(1, 2, 10, 10)
        );

        panelBotones.add(btnImprimir);
        panelBotones.add(btnCerrar);

        add(panelBotones, BorderLayout.SOUTH);

        // Acciones
        btnImprimir.addActionListener(e -> imprimirTicket());

        btnCerrar.addActionListener(e -> dispose());
    }

    // Método para imprimir el boleto
    private void imprimirTicket() {

        try {

            boolean impreso = areaTicket.print();

            if (impreso) {

                JOptionPane.showMessageDialog(
                    this,
                    "Boleto enviado a impresión."
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Se canceló la impresión."
                );
            }

        } catch (PrinterException e) {

            JOptionPane.showMessageDialog(
                this,
                "Error al imprimir: " + e.getMessage()
            );
        }
    }
}
