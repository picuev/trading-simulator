package trading.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import trading.model.Holding;
import trading.model.Stock;
import trading.model.Transaction;

/**
 * Acceso a las tablas stocks, holdings y transactions.
 */
public class TradingDAO {

    // =====================================================================
    //  ACCIONES (tabla stocks)
    // =====================================================================

    // Las 20 acciones, ordenadas por sector y simbolo (para la pantalla Mercado).
    public List<Stock> listarAcciones() throws SQLException {
        String sql = "SELECT * FROM stocks ORDER BY sector, symbol";
        List<Stock> lista = new ArrayList<>();
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(convertirAccion(rs));
            }
        }
        return lista;
    }

    // Busca una accion por su simbolo, ej. "ANDM". Devuelve null si no existe.
    public Stock buscarAccionPorSimbolo(String simbolo) throws SQLException {
        String sql = "SELECT * FROM stocks WHERE symbol = ?";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, simbolo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirAccion(rs);
                }
                return null;
            }
        }
    }

    // Guarda el nuevo precio de una accion (lo usa el simulador de precios).
    public void actualizarPrecio(int idAccion, BigDecimal nuevoPrecio) throws SQLException {
        String sql = "UPDATE stocks SET current_price = ? WHERE id = ?";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, nuevoPrecio);
            ps.setInt(2, idAccion);
            ps.executeUpdate();
        }
    }

    // =====================================================================
    //  PORTAFOLIO (tabla holdings)
    // =====================================================================

    // Todas las acciones que posee un usuario (para la pantalla Portafolio).
    public List<Holding> listarPortafolio(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM holdings WHERE user_id = ?";
        List<Holding> lista = new ArrayList<>();
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirHolding(rs));
                }
            }
        }
        return lista;
    }

    // Cuantas acciones de un tipo tiene el usuario. Devuelve null si no tiene ninguna.
    public Holding buscarHolding(int idUsuario, int idAccion) throws SQLException {
        String sql = "SELECT * FROM holdings WHERE user_id = ? AND stock_id = ?";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idAccion);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertirHolding(rs);
                }
                return null;
            }
        }
    }

    // Primera compra de una accion: crea la fila.
    public void insertarHolding(Holding h) throws SQLException {
        String sql = "INSERT INTO holdings (user_id, stock_id, quantity, avg_buy_price) VALUES (?, ?, ?, ?)";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, h.getIdUsuario());
            ps.setInt(2, h.getIdAccion());
            ps.setInt(3, h.getCantidad());
            ps.setBigDecimal(4, h.getPrecioPromedioCompra());
            ps.executeUpdate();
        }
    }

    // Compra adicional o venta parcial: cambia la cantidad y el precio promedio.
    public void actualizarHolding(Holding h) throws SQLException {
        String sql = "UPDATE holdings SET quantity = ?, avg_buy_price = ? WHERE user_id = ? AND stock_id = ?";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, h.getCantidad());
            ps.setBigDecimal(2, h.getPrecioPromedioCompra());
            ps.setInt(3, h.getIdUsuario());
            ps.setInt(4, h.getIdAccion());
            ps.executeUpdate();
        }
    }

    // Venta de todas las acciones de un tipo: borra la fila.
    public void eliminarHolding(int idUsuario, int idAccion) throws SQLException {
        String sql = "DELETE FROM holdings WHERE user_id = ? AND stock_id = ?";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, idAccion);
            ps.executeUpdate();
        }
    }

    // =====================================================================
    //  HISTORIAL (tabla transactions)
    // =====================================================================

    // Registra una compra o venta.
    public void insertarTransaccion(Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (user_id, stock_id, type, quantity, price, commission, tax, total) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, t.getIdUsuario());
            ps.setInt(2, t.getIdAccion());
            ps.setString(3, t.getTipo());
            ps.setInt(4, t.getCantidad());
            ps.setBigDecimal(5, t.getPrecio());
            ps.setBigDecimal(6, t.getComision());
            ps.setBigDecimal(7, t.getImpuesto());
            ps.setBigDecimal(8, t.getTotal());
            ps.executeUpdate();
        }
    }

    // Todas las operaciones de un usuario, de la mas reciente a la mas antigua.
    public List<Transaction> listarHistorial(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY created_at DESC, id DESC";
        List<Transaction> lista = new ArrayList<>();
        Connection con = DatabaseConnection.getInstancia().conn();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(convertirTransaccion(rs));
                }
            }
        }
        return lista;
    }

    // =====================================================================
    //  Conversion de filas (columnas en ingles) a objetos (en espanol)
    // =====================================================================

    private Stock convertirAccion(ResultSet rs) throws SQLException {
        return new Stock(
                rs.getInt("id"),
                rs.getString("symbol"),
                rs.getString("name"),
                rs.getString("sector"),
                rs.getBigDecimal("current_price"),
                rs.getBigDecimal("previous_close")
        );
    }

    private Holding convertirHolding(ResultSet rs) throws SQLException {
        return new Holding(
                rs.getInt("user_id"),
                rs.getInt("stock_id"),
                rs.getInt("quantity"),
                rs.getBigDecimal("avg_buy_price")
        );
    }

    private Transaction convertirTransaccion(ResultSet rs) throws SQLException {
        return new Transaction(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("stock_id"),
                rs.getString("type"),
                rs.getInt("quantity"),
                rs.getBigDecimal("price"),
                rs.getBigDecimal("commission"),
                rs.getBigDecimal("tax"),
                rs.getBigDecimal("total"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}