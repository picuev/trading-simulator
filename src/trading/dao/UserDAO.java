package trading.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import trading.model.User;

/**
 * Acceso a la tabla users.
 */
public class UserDAO {

    // Busca un usuario por su nombre de usuario (para el login). Devuelve null si no existe.
    public User buscarPorNombreUsuario(String nombreUsuario) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
                return null;
            }
        }
    }

    // Busca un usuario por su id (para leer su saldo actualizado). Devuelve null si no existe.
    public User buscarPorId(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
                return null;
            }
        }
    }

    // Registra un usuario nuevo. El saldo inicial ($10,000) lo pone la base de datos.
    // Devuelve el id generado.
    public int insertar(String nombreUsuario, String hashContrasena,
                        String nombreCompleto, String planComision) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, full_name, commission_plan) "
                   + "VALUES (?, ?, ?, ?)";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombreUsuario);
            ps.setString(2, hashContrasena);
            ps.setString(3, nombreCompleto);
            ps.setString(4, planComision);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Cambia el saldo del usuario (despues de comprar o vender).
    public void actualizarSaldo(int idUsuario, BigDecimal nuevoSaldo) throws SQLException {
        String sql = "UPDATE users SET cash_balance = ? WHERE id = ?";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, nuevoSaldo);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        }
    }

    // Convierte una fila de la tabla users (columnas en ingles) en un objeto User (en espanol).
    private User convertir(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("full_name"),
                rs.getBigDecimal("cash_balance"),
                rs.getString("commission_plan"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}