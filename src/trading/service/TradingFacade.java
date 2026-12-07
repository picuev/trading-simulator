package trading.service;

import java.util.List;
import trading.exception.InsufficientFundsException;
import trading.exception.InsufficientSharesException;
import trading.exception.ValidationException;
import trading.market.PriceObserver;
import trading.model.Holding;
import trading.model.Stock;
import trading.model.Transaction;
import trading.model.User;

/**
 * Patron Facade: unico punto de acceso de las pantallas al sistema.
 * Ningun panel debe usar los DAOs ni escribir SQL directamente.
 */
public interface TradingFacade {

    // ---------- Usuarios (Login / Registro) ----------

    /** Devuelve el usuario si los datos son correctos. */
    User iniciarSesion(String nombreUsuario, String contrasena)
            throws ValidationException;

    /** planComision: "BASIC" o "PREMIUM". El usuario empieza con $10,000. */
    User registrar(String nombreUsuario, String contrasena,
                   String nombreCompleto, String planComision)
            throws ValidationException;

    // ---------- Mercado ----------
    /** Vuelve a leer el usuario de la BD (por ejemplo, para ver su saldo actualizado). */
    User obtenerUsuario(int idUsuario);
    
    /** Las 20 acciones con su precio actual. */
    List<Stock> obtenerAcciones();

    // ---------- Operaciones ----------

    /** Compra al precio actual. Devuelve la transaccion registrada. */
    Transaction comprar(int idUsuario, String simbolo, int cantidad)
            throws ValidationException, InsufficientFundsException;

    /** Vende al precio actual. Devuelve la transaccion registrada. */
    Transaction vender(int idUsuario, String simbolo, int cantidad)
            throws ValidationException, InsufficientSharesException;

    // ---------- Portafolio e Historial ----------

    /** Acciones que el usuario posee ahora. */
    List<Holding> obtenerPortafolio(int idUsuario);

    /** Todas las compras y ventas del usuario, de la mas reciente a la mas antigua. */
    List<Transaction> obtenerHistorial(int idUsuario);

    // ---------- Observer (precios en vivo) ----------

    void agregarObservador(PriceObserver observador);

    void eliminarObservador(PriceObserver observador);
}