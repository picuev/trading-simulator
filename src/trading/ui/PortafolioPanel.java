/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package trading.ui;

/**
 *
 * @author abrah
 */

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import trading.market.PriceObserver;
import trading.model.Holding;
import trading.model.Stock;
import trading.util.Session;

public class PortafolioPanel extends JPanel implements PriceObserver {

    private final MainFrame ventana;
    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    private final JLabel etiquetaEfectivo = new JLabel("-");
    private final JLabel etiquetaInvertido = new JLabel("-");
    private final JLabel etiquetaTotal = new JLabel("-");

    public PortafolioPanel(MainFrame ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("Mi portafolio");
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        add(titulo, BorderLayout.NORTH);
        String[] columnas = {"Símbolo", "Cantidad", "Precio promedio", "Precio actual", "Valor", "Ganancia / Pérdida"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setRowHeight(24);
        tabla.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i = 1; i <= 5; i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(derecha);
        }
        tabla.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object valor,
                    boolean seleccionada, boolean foco, int fila, int columna) {
                java.awt.Component c = super.getTableCellRendererComponent(
                        t, valor, seleccionada, foco, fila, columna);
                setHorizontalAlignment(SwingConstants.RIGHT);
                if (!seleccionada) {
                    String texto = String.valueOf(valor);
                if (texto.startsWith("-")) {
                        c.setForeground(new java.awt.Color(192, 0, 0));
                } else if (!texto.equals("$0.00")) {
                        c.setForeground(new java.awt.Color(0, 128, 0));
                    } else {
                        c.setForeground(t.getForeground());
                    }
                }
                return c;
            }
        });
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel resumen = new JPanel(new GridLayout(1, 3, 10, 0));
        resumen.add(crearTarjeta("Efectivo", etiquetaEfectivo));
        resumen.add(crearTarjeta("Valor invertido", etiquetaInvertido));
        resumen.add(crearTarjeta("Valor total de la cuenta", etiquetaTotal));
        add(resumen, BorderLayout.SOUTH);
        ventana.getFacade().agregarObservador(this);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                cargarDatos();
            }
        });
    }

    private JPanel crearTarjeta(String titulo, JLabel valor) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBorder(javax.swing.BorderFactory.createTitledBorder(titulo));
        valor.setFont(valor.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        valor.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(valor);
        return p;
    }
    @Override
    public void alActualizarPrecios(List<Stock> acciones) {
    if (!Session.haySesion() || !isShowing()) {return;
        } try {
            Map<Integer, Stock> mapa = new HashMap<>();
            for (Stock s : acciones) {
                mapa.put(s.getId(), s);}
            List<Holding> portafolio =
            ventana.getFacade().obtenerPortafolio(Session.getUsuario().getId());
            pintar(portafolio, mapa);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarDatos() {
        try {ventana.refrescarUsuario();
            Map<Integer, Stock> mapa = new HashMap<>();
            for (Stock s : ventana.getFacade().obtenerAcciones()) {mapa.put(s.getId(), s);
            }
            List<Holding> portafolio = ventana.getFacade().obtenerPortafolio(Session.getUsuario().getId());
            pintar(portafolio, mapa);
        } catch (Exception e) {JOptionPane.showMessageDialog(this, e.getMessage(), "Error",
       JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pintar(List<Holding> portafolio, Map<Integer, Stock> mapa) {
        modeloTabla.setRowCount(0);
        BigDecimal valorInvertido = BigDecimal.ZERO;

        for (Holding h : portafolio) {
            Stock accion = mapa.get(h.getIdAccion());
            if (accion == null) {
                continue;}
            BigDecimal cantidad = new BigDecimal(h.getCantidad());
            BigDecimal valor = accion.getPrecioActual().multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
            BigDecimal ganancia = accion.getPrecioActual().subtract(h.getPrecioPromedioCompra()).multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
            valorInvertido = valorInvertido.add(valor);
            modeloTabla.addRow(new Object[]{
                accion.getSimbolo(),
                h.getCantidad(),
                dinero(h.getPrecioPromedioCompra()),
                dinero(accion.getPrecioActual()),
                dinero(valor),
                dinero(ganancia)
            });
        }

        BigDecimal efectivo = Session.getUsuario().getSaldoEfectivo();
        etiquetaEfectivo.setText(dinero(efectivo));
        etiquetaInvertido.setText(dinero(valorInvertido));
        etiquetaTotal.setText(dinero(efectivo.add(valorInvertido)));
    }
    private String dinero(BigDecimal valor) {
    BigDecimal redondeado = valor.setScale(2, RoundingMode.HALF_UP);
    if (redondeado.signum() < 0) {
        return "-$" + redondeado.abs().toPlainString();
    }
    return "$" + redondeado.toPlainString();
}
}
