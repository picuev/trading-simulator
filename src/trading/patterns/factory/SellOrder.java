package trading.patterns.factory;

import trading.exception.InsufficientFundsException;
import trading.exception.InsufficientSharesException;
import trading.exception.ValidationException;
import trading.model.Transaction;
import trading.service.TradingFacade;

/**
 * PRODUCTO CONCRETO: orden de venta.
 */
public class SellOrder implements Order {

    private final String simbolo;
    private final int cantidad;

    public SellOrder(String simbolo, int cantidad) {
        this.simbolo = simbolo;
        this.cantidad = cantidad;
    }

    @Override
    public Transaction ejecutar(TradingFacade facade, int idUsuario)
            throws ValidationException, InsufficientFundsException, InsufficientSharesException {
        return facade.vender(idUsuario, simbolo, cantidad);
    }
}