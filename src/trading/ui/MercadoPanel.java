package trading.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import trading.market.PriceObserver;
import trading.model.Stock;

/**
 * Pantalla de Mercado: muestra las 20 acciones con su precio y % de cambio.
 * Implementa PriceObserver (patron Observer): el MarketSimulator la avisa
 * cada 5 segundos y la tabla se refresca sola.
 */
public class MercadoPanel extends JPanel implements PriceObserver {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final MainFrame ventana;
    private final DefaultTableModel modelo;
    private final JTable tabla;

    public MercadoPanel(MainFrame ventana) {
        this.ventana = ventana;
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ---- Titulo ----
        JLabel titulo = new JLabel("Mercado de acciones", SwingConstants.LEFT);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 22f));
        JLabel subtitulo = new JLabel("Los precios se actualizan cada 5 segundos");
        JPanel norte = new JPanel(new BorderLayout());
        norte.add(titulo, BorderLayout.NORTH);
        norte.add(subtitulo, BorderLayout.SOUTH);
        add(norte, BorderLayout.NORTH);

        // ---- Tabla (no editable) ----
        modelo = new DefaultTableModel(
                new String[]{"Símbolo", "Nombre", "Sector", "Precio", "Cambio %"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.setAutoCreateRowSorter(true);
        tabla.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        tabla.getColumnModel().getColumn(3).setCellRenderer(derecha);
        tabla.getColumnModel().getColumn(4).setCellRenderer(new RenderizadorCambio());

        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // ---- Boton ----
        JButton btnOperar = new JButton("Comprar / Vender");
        btnOperar.addActionListener(e -> ventana.mostrarPantalla(MainFrame.ORDEN));
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        sur.add(btnOperar);
        add(sur, BorderLayout.SOUTH);

        // ---- Observer: suscribirse a los cambios de precio ----
        ventana.getFacade().agregarObservador(this);

        // Carga inicial cada vez que se abre la pantalla
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarDatos();
            }
        });
    }

    /** Lee las acciones por la Facade y llena la tabla. */
    private void cargarDatos() {
        try {
            llenarTabla(ventana.getFacade().obtenerAcciones());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Patron Observer: el simulador llama a este metodo (en el hilo de Swing). */
    @Override
    public void alActualizarPrecios(List<Stock> acciones) {
        llenarTabla(acciones);
    }

    private void llenarTabla(List<Stock> acciones) {
        // Conservar la fila seleccionada (por simbolo) al refrescar
        String simboloSeleccionado = null;
        int filaVista = tabla.getSelectedRow();
        if (filaVista >= 0) {
            simboloSeleccionado = (String) modelo.getValueAt(tabla.convertRowIndexToModel(filaVista), 0);
        }

        modelo.setRowCount(0);
        for (Stock s : acciones) {
            modelo.addRow(new Object[]{
                s.getSimbolo(),
                s.getNombre(),
                s.getSector(),
                "$" + s.getPrecioActual().setScale(2, RoundingMode.HALF_UP).toPlainString(),
                formatearCambio(calcularCambio(s))
            });
        }

        if (simboloSeleccionado != null) {
            for (int i = 0; i < modelo.getRowCount(); i++) {
                if (simboloSeleccionado.equals(modelo.getValueAt(i, 0))) {
                    int vista = tabla.convertRowIndexToView(i);
                    tabla.setRowSelectionInterval(vista, vista);
                    break;
                }
            }
        }
    }

    /** % cambio = (precioActual - precioCierreAnterior) / precioCierreAnterior * 100 */
    private BigDecimal calcularCambio(Stock s) {
        BigDecimal cierre = s.getPrecioCierreAnterior();
        if (cierre == null || cierre.signum() == 0) {
            return BigDecimal.ZERO.setScale(2);
        }
        return s.getPrecioActual().subtract(cierre)
                .multiply(CIEN)
                .divide(cierre, 2, RoundingMode.HALF_UP);
    }

    private String formatearCambio(BigDecimal cambio) {
        String signo = cambio.signum() > 0 ? "+" : "";
        return signo + cambio.toPlainString() + "%";
    }

    /** Verde si sube, rojo si baja, alineado a la derecha. */
    private static class RenderizadorCambio extends DefaultTableCellRenderer {

        RenderizadorCambio() {
            setHorizontalAlignment(SwingConstants.RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor,
                boolean seleccionada, boolean foco, int fila, int columna) {
            Component c = super.getTableCellRendererComponent(tabla, valor, seleccionada, foco, fila, columna);
            if (!seleccionada) {
                String texto = String.valueOf(valor);
                if (texto.startsWith("+")) {
                    c.setForeground(new Color(0, 130, 0));
                } else if (texto.startsWith("-")) {
                    c.setForeground(new Color(190, 0, 0));
                } else {
                    c.setForeground(tabla.getForeground());
                }
            }
            return c;
        }
    }
}
