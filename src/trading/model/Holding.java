package trading.model;

import java.math.BigDecimal;

public class Holding {

    private int idUsuario;                   // user_id
    private int idAccion;                    // stock_id
    private int cantidad;                    // quantity
    private BigDecimal precioPromedioCompra; // avg_buy_price

    public Holding() {
    }

    public Holding(int idUsuario, int idAccion, int cantidad, BigDecimal precioPromedioCompra) {
        this.idUsuario = idUsuario;
        this.idAccion = idAccion;
        this.cantidad = cantidad;
        this.precioPromedioCompra = precioPromedioCompra;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdAccion() { return idAccion; }
    public void setIdAccion(int idAccion) { this.idAccion = idAccion; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecioPromedioCompra() { return precioPromedioCompra; }
    public void setPrecioPromedioCompra(BigDecimal precioPromedioCompra) { this.precioPromedioCompra = precioPromedioCompra; }
}