package trading.market;

import java.util.List;
import trading.model.Stock;

/**
 * Patron Observer: las pantallas que quieran enterarse
 * de los cambios de precio implementan esta interfaz.
 */
public interface PriceObserver {

    /** Se llama cada vez que el simulador actualiza los precios. */
    void alActualizarPrecios(List<Stock> acciones);
}