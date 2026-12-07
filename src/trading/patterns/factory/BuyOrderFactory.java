package trading.patterns.factory;

/**
 * CREADOR CONCRETO: fabrica órdenes de compra.
 */
public class BuyOrderFactory extends OrderFactory {

    @Override
    public Order crearOrden(String simbolo, int cantidad) {
        return new BuyOrder(simbolo, cantidad);
    }
}