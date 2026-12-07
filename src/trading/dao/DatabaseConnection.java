package trading.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Patron Singleton: una sola conexion a la base de datos para toda la aplicacion.
 */
public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/trading_simulator?useSSL=false&serverTimezone=America/Lima";
    private static final String USER = "root";
    private static final String PASSWORD = "";      // XAMPP: root sin contrasena

    // 1. La unica instancia
    private static DatabaseConnection instancia;

    private Connection conexion;

    // 2. Constructor privado: nadie puede hacer "new DatabaseConnection()"
    private DatabaseConnection() {
    }

    // 3. Metodo de acceso: siempre devuelve la misma instancia
    public static DatabaseConnection getInstancia() {
        if (instancia == null) {
            instancia = new DatabaseConnection();
        }
        return instancia;
    }

    // Reutiliza la conexion si ya existe
    public Connection conn() {
        try {
            if (conexion == null || conexion.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            }
            return conexion;
        } catch (ClassNotFoundException | SQLException e) {
            JOptionPane.showMessageDialog(null, "Error de conexión BD: " + e.getMessage());
            return null;
        }
    }
}