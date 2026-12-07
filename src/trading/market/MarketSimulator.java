package trading.market;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.Timer;
import trading.dao.TradingDAO;
import trading.model.Stock;

/**
 * Patron Observer (sujeto): cada 5 segundos cambia el precio de las acciones
 * y avisa a todas las pantallas suscritas.
 * No conoce ninguna pantalla concreta: solo la interfaz PriceObserver.
 */
public class MarketSimulator {

    private static final int INTERVALO_MS = 5000;                           // 5 segundos
    private static final double VARIACION_MAXIMA = 0.02;                    // +-2%
    private static final BigDecimal PRECIO_MINIMO = new BigDecimal("1.00");

    // Un solo simulador para toda la aplicacion
    private static MarketSimulator instancia;

    // Lista de suscriptores (pantallas que quieren enterarse de los cambios)
    private final List<PriceObserver> observadores = new CopyOnWriteArrayList<>();

    private final TradingDAO tradingDAO = new TradingDAO();
    private final Random aleatorio = new Random();
    private final Timer temporizador;

    private MarketSimulator() {
        // El Timer de Swing ejecuta actualizarPrecios() cada 5 s en el hilo de la interfaz
        temporizador = new Timer(INTERVALO_MS, e -> actualizarPrecios());
    }

    public static MarketSimulator getInstancia() {
        if (instancia == null) {
            instancia = new MarketSimulator();
        }
        return instancia;
    }

    // ---------- Suscripcion (Observer) ----------

    public void agregarObservador(PriceObserver observador) {
        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    public void eliminarObservador(PriceObserver observador) {
        observadores.remove(observador);
    }

    private void notificar(List<Stock> acciones) {
        for (PriceObserver observador : observadores) {
            observador.alActualizarPrecios(acciones);
        }
    }

    // ---------- Encender / apagar ----------

    public void iniciar() {
        if (!temporizador.isRunning()) {
            temporizador.start();
        }
    }

    public void detener() {
        temporizador.stop();
    }

    // ---------- Logica del simulador ----------

    private void actualizarPrecios() {
        try {
            List<Stock> acciones = tradingDAO.listarAcciones();
            for (Stock accion : acciones) {
                // Numero al azar entre -2% y +2%
                double cambio = (aleatorio.nextDouble() * 2 - 1) * VARIACION_MAXIMA;
                BigDecimal nuevoPrecio = accion.getPrecioActual()
                        .multiply(BigDecimal.valueOf(1 + cambio))
                        .setScale(2, RoundingMode.HALF_UP);
                if (nuevoPrecio.compareTo(PRECIO_MINIMO) < 0) {
                    nuevoPrecio = PRECIO_MINIMO;   // ninguna accion baja de $1.00
                }
                tradingDAO.actualizarPrecio(accion.getId(), nuevoPrecio);
                accion.setPrecioActual(nuevoPrecio);
            }
            notificar(acciones);
        } catch (SQLException e) {
            // Si falla una vez, se intenta de nuevo en el siguiente ciclo
            System.err.println("Error al actualizar precios: " + e.getMessage());
        }
    }
}