
package trading.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import trading.market.PriceObserver;
import trading.model.Stock;
import trading.model.Transaction;
import trading.model.User;
import trading.patterns.factory.BuyOrderFactory;
import trading.patterns.factory.OrderFactory;
import trading.patterns.factory.SellOrderFactory;
import trading.util.Session;

/**
 * Pantalla Comprar / Vender (Integrante 3).
 * Usa el patrón Factory Method: la pantalla elige la fábrica según
 * COMPRA/VENTA y nunca instancia BuyOrder ni SellOrder directamente.
 * Implementa PriceObserver para mantener el precio y la vista previa al día.
 */
public class OrdenPanel extends JPanel implements PriceObserver {

    private static final BigDecimal TASA_BASICA = new BigDecimal("0.01");
    private static final BigDecimal COMISION_PREMIUM = new BigDecimal("2.00");
    private static final BigDecimal TASA_IGV = new BigDecimal("0.18");

    private final MainFrame ventana;

    private final JComboBox<Stock> cmbAccion = new JComboBox<>();
    private final JRadioButton rbCompra = new JRadioButton("COMPRA", true);
    private final JRadioButton rbVenta = new JRadioButton("VENTA");
    private final JTextField txtCantidad = new JTextField(10);
    private final JLabel lblSaldo = new JLabel("-");
    private final JLabel lblPlan = new JLabel("-");
    private final JLabel lblPrecio = new JLabel("-");
    private final JLabel lblMonto = new JLabel("-");
    private final JLabel lblComision = new JLabel("-");
    private final JLabel lblIgv = new JLabel("-");
    private final JLabel lblTotal = new JLabel("-");
    private final JButton btnEjecutar = new JButton("Ejecutar orden");

    // Precios más recientes por id de acción (se actualizan con el Observer)
    private final Map<Integer, Stock> accionesPorId = new HashMap<>();
    private boolean cargando = false;

    public OrdenPanel(MainFrame ventana) {
        this.ventana = ventana;
        construirInterfaz();
        configurarEventos();
        cargarDatos();
        ventana.getFacade().agregarObservador(this);
    }

    // ------------------------------------------------------------------
    // Construcción de la interfaz
    // ------------------------------------------------------------------
    private void construirInterfaz() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titulo = new JLabel("Comprar / Vender acciones");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        add(titulo, BorderLayout.NORTH);

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbCompra);
        grupo.add(rbVenta);
        JPanel panelTipo = new JPanel();
        panelTipo.add(rbCompra);
        panelTipo.add(rbVenta);

        int fila = 0;
        agregarFila(formulario, c, fila++, "Saldo disponible:", lblSaldo);
        agregarFila(formulario, c, fila++, "Plan de comisión:", lblPlan);
        agregarFila(formulario, c, fila++, "Acción:", cmbAccion);
        agregarFila(formulario, c, fila++, "Operación:", panelTipo);
        agregarFila(formulario, c, fila++, "Cantidad:", txtCantidad);
        agregarFila(formulario, c, fila++, "Precio actual:", lblPrecio);
        agregarFila(formulario, c, fila++, "Monto:", lblMonto);
        agregarFila(formulario, c, fila++, "Comisión:", lblComision);
        agregarFila(formulario, c, fila++, "IGV (18% de la comisión):", lblIgv);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD));
        agregarFila(formulario, c, fila++, "Total estimado:", lblTotal);

        c.gridx = 1;
        c.gridy = fila;
        formulario.add(btnEjecutar, c);

        add(formulario, BorderLayout.CENTER);
    }

    private void agregarFila(JPanel panel, GridBagConstraints c, int fila, String texto,
            java.awt.Component componente) {
        c.gridx = 0;
        c.gridy = fila;
        panel.add(new JLabel(texto), c);
        c.gridx = 1;
        panel.add(componente, c);
    }

    private void configurarEventos() {
        cmbAccion.addActionListener(e -> actualizarVistaPrevia());
        rbCompra.addActionListener(e -> actualizarVistaPrevia());
        rbVenta.addActionListener(e -> actualizarVistaPrevia());
        txtCantidad.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarVistaPrevia(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarVistaPrevia(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarVistaPrevia(); }
        });
        btnEjecutar.addActionListener(e -> ejecutarOrden());

        // Recarga los datos cada vez que se abre la pantalla
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentShown(java.awt.event.ComponentEvent e) { cargarDatos(); }
        });
    }

    // ------------------------------------------------------------------
    // Carga de datos
    // ------------------------------------------------------------------
    private void cargarDatos() {
        try {
            if (Session.haySesion()) {
                ventana.refrescarUsuario();
            }
            List<Stock> acciones = ventana.getFacade().obtenerAcciones();

            Stock seleccionada = (Stock) cmbAccion.getSelectedItem();
            String simboloSeleccionado = seleccionada != null ? seleccionada.getSimbolo() : null;

            cargando = true;
            cmbAccion.removeAllItems();
            accionesPorId.clear();
            Stock aSeleccionar = null;
            for (Stock accion : acciones) {
                cmbAccion.addItem(accion);
                accionesPorId.put(accion.getId(), accion);
                if (accion.getSimbolo().equals(simboloSeleccionado)) {
                    aSeleccionar = accion;
                }
            }
            if (aSeleccionar != null) {
                cmbAccion.setSelectedItem(aSeleccionar);
            }
            cargando = false;
        } catch (Exception e) {
            cargando = false;
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        actualizarEncabezado();
        actualizarVistaPrevia();
    }

    private void actualizarEncabezado() {
        User usuario = Session.haySesion() ? Session.getUsuario() : null;
        if (usuario == null) {
            lblSaldo.setText("-");
            lblPlan.setText("-");
        } else {
            lblSaldo.setText(formatoDinero(usuario.getSaldoEfectivo()));
            lblPlan.setText(usuario.getPlanComision());
        }
    }

    // ------------------------------------------------------------------
    // Observer: precios en vivo
    // ------------------------------------------------------------------
    @Override
    public void alActualizarPrecios(List<Stock> acciones) {
        for (Stock accion : acciones) {
            accionesPorId.put(accion.getId(), accion);
        }
        actualizarVistaPrevia();
    }

    // ------------------------------------------------------------------
    // Vista previa del costo (fórmulas del punto 6 del contexto)
    // Cuando existan Decorator y Strategy se pueden usar aquí.
    // ------------------------------------------------------------------
    private void actualizarVistaPrevia() {
        if (cargando) {
            return;
        }
        Stock seleccionada = (Stock) cmbAccion.getSelectedItem();
        if (seleccionada == null) {
            limpiarVistaPrevia();
            lblPrecio.setText("-");
            return;
        }
        BigDecimal precio = accionesPorId.getOrDefault(seleccionada.getId(), seleccionada).getPrecioActual();
        lblPrecio.setText(formatoDinero(precio));

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            limpiarVistaPrevia();
            return;
        }
        if (cantidad <= 0) {
            limpiarVistaPrevia();
            return;
        }

        BigDecimal monto = precio.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal comision = calcularComision(monto);
        BigDecimal impuesto = comision.multiply(TASA_IGV).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = rbCompra.isSelected()
                ? monto.add(comision).add(impuesto)
                : monto.subtract(comision).subtract(impuesto);

        lblMonto.setText(formatoDinero(monto));
        lblComision.setText(formatoDinero(comision));
        lblIgv.setText(formatoDinero(impuesto));
        lblTotal.setText(formatoDinero(total));
    }

    private BigDecimal calcularComision(BigDecimal monto) {
        User usuario = Session.haySesion() ? Session.getUsuario() : null;
        if (usuario != null && "PREMIUM".equals(usuario.getPlanComision())) {
            return COMISION_PREMIUM.setScale(2, RoundingMode.HALF_UP);
        }
        return monto.multiply(TASA_BASICA).setScale(2, RoundingMode.HALF_UP);
    }

    private void limpiarVistaPrevia() {
        lblMonto.setText("-");
        lblComision.setText("-");
        lblIgv.setText("-");
        lblTotal.setText("-");
    }

    // ------------------------------------------------------------------
    // Ejecución de la orden mediante Factory Method
    // ------------------------------------------------------------------
    private void ejecutarOrden() {
        try {
            if (!Session.haySesion()) {
                JOptionPane.showMessageDialog(this, "Debes iniciar sesión.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            Stock seleccionada = (Stock) cmbAccion.getSelectedItem();
            if (seleccionada == null) {
                JOptionPane.showMessageDialog(this, "Selecciona una acción.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            int cantidad;
            try {
                cantidad = Integer.parseInt(txtCantidad.getText().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser un número entero.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Factory Method: se elige la fábrica y ella crea la orden
            OrderFactory fabrica = rbCompra.isSelected() ? new BuyOrderFactory() : new SellOrderFactory();
            Transaction transaccion = fabrica.crearOrden(seleccionada.getSimbolo(), cantidad)
                    .ejecutar(ventana.getFacade(), Session.getUsuario().getId());

            ventana.refrescarUsuario();
            actualizarEncabezado();
            txtCantidad.setText("");

            String tipo = "BUY".equals(transaccion.getTipo()) ? "Compra" : "Venta";
            JOptionPane.showMessageDialog(this,
                    tipo + " ejecutada: " + transaccion.getCantidad() + " x " + seleccionada.getSimbolo()
                    + "\nPrecio: " + formatoDinero(transaccion.getPrecio())
                    + "\nComisión: " + formatoDinero(transaccion.getComision())
                    + "\nIGV: " + formatoDinero(transaccion.getImpuesto())
                    + "\nTotal: " + formatoDinero(transaccion.getTotal()),
                    "Orden ejecutada", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String formatoDinero(BigDecimal valor) {
        return "$" + valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}