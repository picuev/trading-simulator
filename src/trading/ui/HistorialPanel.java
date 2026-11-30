/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package trading.ui;

/**
 *
 * @author abrah
 */

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import trading.model.Stock;
import trading.model.Transaction;
import trading.util.Session;

public class HistorialPanel extends JPanel {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final MainFrame ventana;
    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JLabel etiquetaResumen;

    public HistorialPanel(MainFrame ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("Historial de transacciones");
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        add(titulo, BorderLayout.NORTH);

        String[] columnas = {"Fecha", "Tipo", "Símbolo", "Cantidad",
                             "Precio", "Comisión", "IGV", "Total"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;}
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 3; i <= 7; i++) {tabla.getColumnModel().getColumn(i).setCellRenderer(derecha);
        }
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel inferior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        etiquetaResumen = new JLabel(" ");
        JButton botonActualizar = new JButton("Actualizar");
        botonActualizar.addActionListener(e -> cargarDatos());
        inferior.add(botonActualizar);
        inferior.add(etiquetaResumen);
        add(inferior, BorderLayout.SOUTH);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                cargarDatos();
            }
        });
    }

    private void cargarDatos() {
        try {int idUsuario = Session.getUsuario().getId();
Map<Integer, Stock> acciones = new HashMap<>();for (Stock s : ventana.getFacade().obtenerAcciones()) {
                acciones.put(s.getId(), s);
            }
List<Transaction> historial = ventana.getFacade().obtenerHistorial(idUsuario);
modeloTabla.setRowCount(0);
            for (Transaction t : historial) {Stock accion = acciones.get(t.getIdAccion());
                String simbolo = (accion != null) ? accion.getSimbolo() : "?";
                String tipo = "BUY".equals(t.getTipo()) ? "Compra" : "Venta";

                modeloTabla.addRow(new Object[]{
                    t.getFechaCreacion().format(FORMATO_FECHA),
                    tipo,
                    simbolo,
                    t.getCantidad(),
                    formatear(t.getPrecio()),
                    formatear(t.getComision()),
                    formatear(t.getImpuesto()),
                    formatear(t.getTotal())
                });
            }
            etiquetaResumen.setText(historial.size() + " transacciones");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatear(BigDecimal valor) {
        return "$" + valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}