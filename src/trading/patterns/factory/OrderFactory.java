package trading.patterns.factory;

/**
 * CREADOR del patrón Factory Method.
 * Declara el método fábrica crearOrden(...); cada subclase decide
 * qué tipo concreto de Order instanciar.
 */
public abstract class OrderFactory {

    public abstract Order crearOrden(String simbolo, int cantidad);
}