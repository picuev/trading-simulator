package trading.patterns.factory;

import trading.exception.InsufficientFundsException;
import trading.exception.InsufficientSharesException;
import trading.exception.ValidationException;
import trading.model.Transaction;
import trading.service.TradingFacade;

/**
 * PRODUCTO del patrón Factory Method.
 * Representa una orden de mercado (compra o venta) que se puede ejecutar
 * sin que quien la use sepa de qué tipo concreta es.
 */
public interface Order {

    Transaction ejecutar(TradingFacade facade, int idUsuario)
            throws ValidationException, InsufficientFundsException, InsufficientSharesException;
}