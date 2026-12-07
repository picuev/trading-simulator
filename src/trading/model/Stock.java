package trading.model;

import java.math.BigDecimal;

public class Stock {

    private int id;                          // id
    private String simbolo;                  // symbol
    private String nombre;                   // name
    private String sector;                   // sector
    private BigDecimal precioActual;         // current_price
    private BigDecimal precioCierreAnterior; // previous_close

    public Stock() {
    }

    public Stock(int id, String simbolo, String nombre, String sector,
                 BigDecimal precioActual, BigDecimal precioCierreAnterior) {
        this.id = id;
        this.simbolo = simbolo;
        this.nombre = nombre;
        this.sector = sector;
        this.precioActual = precioActual;
        this.precioCierreAnterior = precioCierreAnterior;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getSimbolo() { return simbolo; }
    public void setSimbolo(String simbolo) { this.simbolo = simbolo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public BigDecimal getPrecioActual() { return precioActual; }
    public void setPrecioActual(BigDecimal precioActual) { this.precioActual = precioActual; }

    public BigDecimal getPrecioCierreAnterior() { return precioCierreAnterior; }
    public void setPrecioCierreAnterior(BigDecimal precioCierreAnterior) { this.precioCierreAnterior = precioCierreAnterior; }

    // Texto que se muestra en listas desplegables: "ANDM - Andes Mining S.A."
    @Override
    public String toString() {
        return simbolo + " - " + nombre;
    }
}