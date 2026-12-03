package trading.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import trading.model.User;

/**
 * Pantalla de Login y Registro.
 * No escribe SQL ni usa DAOs: todo pasa por la Facade (ventana.getFacade()).
 * Las validaciones las hace la Facade; aqui solo se muestra e.getMessage().
 */
public class LoginPanel extends JPanel {

    private final MainFrame ventana;

    // ---- Login ----
    private final JTextField txtUsuarioLogin = new JTextField(18);
    private final JPasswordField txtContrasenaLogin = new JPasswordField(18);

    // ---- Registro ----
    private final JTextField txtNombreCompleto = new JTextField(18);
    private final JTextField txtUsuarioRegistro = new JTextField(18);
    private final JPasswordField txtContrasenaRegistro = new JPasswordField(18);
    private final JComboBox<String> cmbPlan = new JComboBox<>(new String[]{"BASIC", "PREMIUM"});

    public LoginPanel(MainFrame ventana) {
        this.ventana = ventana;
        setLayout(new GridBagLayout());

        JPanel caja = new JPanel(new BorderLayout(0, 12));
        caja.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel titulo = new JLabel("Virtual Trading Simulator", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 24f));
        caja.add(titulo, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Iniciar sesión", crearPanelLogin());
        pestanas.addTab("Registrarse", crearPanelRegistro());
        caja.add(pestanas, BorderLayout.CENTER);

        add(caja);

        // Al volver a esta pantalla (cerrar sesion) se limpian los campos
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                limpiarCampos();
            }
        });
    }

    // =====================================================================
    //  Construccion de las pestanas
    // =====================================================================

    private JPanel crearPanelLogin() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        agregarFila(panel, 0, "Usuario:", txtUsuarioLogin);
        agregarFila(panel, 1, "Contraseña:", txtContrasenaLogin);

        JButton btnEntrar = new JButton("Entrar");
        btnEntrar.addActionListener(e -> iniciarSesion());
        agregarBoton(panel, 2, btnEntrar);

        // Enter en cualquiera de los campos tambien inicia sesion
        txtUsuarioLogin.addActionListener(e -> iniciarSesion());
        txtContrasenaLogin.addActionListener(e -> iniciarSesion());
        return panel;
    }

    private JPanel crearPanelRegistro() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        agregarFila(panel, 0, "Nombre completo:", txtNombreCompleto);
        agregarFila(panel, 1, "Usuario:", txtUsuarioRegistro);
        agregarFila(panel, 2, "Contraseña (mín. 6):", txtContrasenaRegistro);
        agregarFila(panel, 3, "Plan de comisión:", cmbPlan);

        JButton btnRegistrar = new JButton("Crear cuenta y entrar");
        btnRegistrar.addActionListener(e -> registrar());
        agregarBoton(panel, 4, btnRegistrar);

        JLabel nota = new JLabel("<html><center>BASIC: comisión 1% del monto<br>"
                + "PREMIUM: comisión fija de $2.00<br>"
                + "Saldo inicial: $10,000</center></html>", SwingConstants.CENTER);
        nota.setFont(nota.getFont().deriveFont(Font.PLAIN, 12f));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 5, 0, 5);
        panel.add(nota, gbc);
        return panel;
    }

    private void agregarFila(JPanel panel, int fila, String texto, java.awt.Component campo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = fila;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        panel.add(new JLabel(texto), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, gbc);
    }

    private void agregarBoton(JPanel panel, int fila, JButton boton) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        panel.add(boton, gbc);
    }

    // =====================================================================
    //  Acciones
    // =====================================================================

    private void iniciarSesion() {
        try {
            String usuario = txtUsuarioLogin.getText().trim();
            String contrasena = new String(txtContrasenaLogin.getPassword());
            User user = ventana.getFacade().iniciarSesion(usuario, contrasena);
            ventana.iniciarSesion(user);
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void registrar() {
        try {
            String nombre = txtNombreCompleto.getText().trim();
            String usuario = txtUsuarioRegistro.getText().trim();
            String contrasena = new String(txtContrasenaRegistro.getPassword());
            String plan = (String) cmbPlan.getSelectedItem();
            User user = ventana.getFacade().registrar(usuario, contrasena, nombre, plan);
            ventana.iniciarSesion(user);
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private void mostrarError(Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void limpiarCampos() {
        txtUsuarioLogin.setText("");
        txtContrasenaLogin.setText("");
        txtNombreCompleto.setText("");
        txtUsuarioRegistro.setText("");
        txtContrasenaRegistro.setText("");
        cmbPlan.setSelectedIndex(0);
    }
}
