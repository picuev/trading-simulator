package trading.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import trading.market.MarketSimulator;
import trading.model.User;
import trading.service.TradingFacade;
import trading.service.TradingFacadeImpl;
import trading.util.Session;

/**
 * Ventana principal. Usa CardLayout: todas las pantallas viven aqui
 * y se muestra una a la vez.
 */
public class MainFrame extends JFrame {

    // Nombres de las pantallas (usar estas constantes para navegar)
    public static final String LOGIN = "LOGIN";
    public static final String MERCADO = "MERCADO";
    public static final String ORDEN = "ORDEN";
    public static final String PORTAFOLIO = "PORTAFOLIO";
    public static final String HISTORIAL = "HISTORIAL";

    // Una sola Facade para toda la aplicacion
    private final TradingFacade facade = new TradingFacadeImpl();

    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenedor = new JPanel(tarjetas);
    private final JMenuBar menu = new JMenuBar();

    public MainFrame() {
        super("Trading Simulator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);   // centrada en la pantalla

        // ---- Pantallas ----
        // Cada integrante reemplaza SU linea por su panel, por ejemplo:
        //   contenedor.add(new MercadoPanel(this), MERCADO);
        contenedor.add(crearLoginTemporal(), LOGIN);                              // Integrante 2
        contenedor.add(crearMarcador("Mercado", "Integrante 2"), MERCADO);          // Integrante 2
        contenedor.add(crearMarcador("Comprar / Vender", "Integrante 3"), ORDEN);   // Integrante 3
        contenedor.add(crearMarcador("Portafolio", "Integrante 4"), PORTAFOLIO);    // Integrante 4
        contenedor.add(crearMarcador("Historial", "Integrante 5"), HISTORIAL);      // Integrante 5
        add(contenedor, BorderLayout.CENTER);

        // ---- Menu (solo visible con sesion iniciada) ----
        crearMenu();
        menu.setVisible(false);
        setJMenuBar(menu);

        // Al cerrar la ventana, apagar el simulador
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                MarketSimulator.getInstancia().detener();
            }
        });

        mostrarPantalla(LOGIN);
    }

    // =====================================================================
    //  Metodos que usan las pantallas de los integrantes
    // =====================================================================

    /** La Facade: el unico acceso al sistema. */
    public TradingFacade getFacade() {
        return facade;
    }

    /** Cambia a otra pantalla. Ej: ventana.mostrarPantalla(MainFrame.PORTAFOLIO) */
    public void mostrarPantalla(String nombre) {
        tarjetas.show(contenedor, nombre);
    }

    /** Llamar despues de un login o registro exitoso. */
    public void iniciarSesion(User usuario) {
        Session.iniciar(usuario);
        setTitle("Trading Simulator - " + usuario.getNombreCompleto());
        menu.setVisible(true);
        MarketSimulator.getInstancia().iniciar();
        mostrarPantalla(MERCADO);
    }

    /** Vuelve al login y apaga el simulador. */
    public void cerrarSesion() {
        Session.cerrar();
        MarketSimulator.getInstancia().detener();
        setTitle("Trading Simulator");
        menu.setVisible(false);
        mostrarPantalla(LOGIN);
    }

    /** Vuelve a leer el usuario de la BD (por ejemplo, su saldo despues de comprar). */
    public void refrescarUsuario() {
        if (Session.haySesion()) {
            Session.iniciar(facade.obtenerUsuario(Session.getUsuario().getId()));
        }
    }

    // =====================================================================
    //  Menu
    // =====================================================================

    private void crearMenu() {
        JMenu irA = new JMenu("Ir a");
        irA.add(crearOpcion("Mercado", MERCADO));
        irA.add(crearOpcion("Comprar / Vender", ORDEN));
        irA.add(crearOpcion("Portafolio", PORTAFOLIO));
        irA.add(crearOpcion("Historial", HISTORIAL));

        JMenu cuenta = new JMenu("Cuenta");
        JMenuItem salir = new JMenuItem("Cerrar sesión");
        salir.addActionListener(e -> cerrarSesion());
        cuenta.add(salir);

        menu.add(irA);
        menu.add(cuenta);
    }

    private JMenuItem crearOpcion(String texto, String pantalla) {
        JMenuItem opcion = new JMenuItem(texto);
        opcion.addActionListener(e -> mostrarPantalla(pantalla));
        return opcion;
    }

    // =====================================================================
    //  Pantallas temporales (se borran cuando cada integrante entregue la suya)
    // =====================================================================

    private JPanel crearMarcador(String pantalla, String responsable) {
        JPanel panel = new JPanel(new GridBagLayout());
        JLabel texto = new JLabel("<html><center>Pantalla: " + pantalla
                + "<br>Pendiente: " + responsable + "</center></html>", SwingConstants.CENTER);
        texto.setFont(texto.getFont().deriveFont(Font.PLAIN, 20f));
        panel.add(texto);
        return panel;
    }

    // Login de prueba: entra con el usuario demo para poder probar la navegacion
    private JPanel crearLoginTemporal() {
        JPanel caja = new JPanel();
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        caja.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel texto = new JLabel("<html><center>Pantalla: Login / Registro<br>"
                + "Pendiente: Integrante 2</center></html>", SwingConstants.CENTER);
        texto.setFont(texto.getFont().deriveFont(Font.PLAIN, 20f));
        JButton entrarDemo = new JButton("Entrar como demo_basic (prueba)");
        entrarDemo.addActionListener(e -> {
            try {
                iniciarSesion(facade.iniciarSesion("demo_basic", "demo123"));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        caja.add(texto);
        caja.add(entrarDemo);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.add(caja);
        return panel;
    }
    
        // Punto de inicio de la aplicacion: abre la ventana principal
    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
    
}
