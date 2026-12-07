package trading.patterns.factory;

/**
 * CREADOR CONCRETO: fabrica órdenes de venta.
 */
public class SellOrderFactory extends OrderFactory {

    @Override
    public Order crearOrden(String simbolo, int cantidad) {
        return new SellOrder(simbolo, cantidad);
    }
}