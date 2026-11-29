package trading.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {

    private int id;                      // id
    private int idUsuario;               // user_id
    private int idAccion;                // stock_id
    private String tipo;                 // type: "BUY" o "SELL"
    private int cantidad;                // quantity
    private BigDecimal precio;           // price (por accion)
    private BigDecimal comision;         // commission
    private BigDecimal impuesto;         // tax (IGV = 18% de la comision)
    private BigDecimal total;            // total
    private LocalDateTime fechaCreacion; // created_at

    public Transaction() {
    }

    public Transaction(int id, int idUsuario, int idAccion, String tipo, int cantidad,
                       BigDecimal precio, BigDecimal comision, BigDecimal impuesto,
                       BigDecimal total, LocalDateTime fechaCreacion) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.idAccion = idAccion;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.precio = precio;
        this.comision = comision;
        this.impuesto = impuesto;
        this.total = total;
        this.fechaCreacion = fechaCreacion;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdAccion() { return idAccion; }
    public void setIdAccion(int idAccion) { this.idAccion = idAccion; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }

    public BigDecimal getComision() { return comision; }
    public void setComision(BigDecimal comision) { this.comision = comision; }

    public BigDecimal getImpuesto() { return impuesto; }
    public void setImpuesto(BigDecimal impuesto) { this.impuesto = impuesto; }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}