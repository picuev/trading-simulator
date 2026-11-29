package trading.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class User {

    private int id;                     // id
    private String nombreUsuario;       // username
    private String hashContrasena;      // password_hash (SHA-256)
    private String nombreCompleto;      // full_name
    private BigDecimal saldoEfectivo;   // cash_balance
    private String planComision;        // commission_plan: "BASIC" o "PREMIUM"
    private LocalDateTime fechaCreacion; // created_at

    public User() {
    }

    public User(int id, String nombreUsuario, String hashContrasena, String nombreCompleto,
                BigDecimal saldoEfectivo, String planComision, LocalDateTime fechaCreacion) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.hashContrasena = hashContrasena;
        this.nombreCompleto = nombreCompleto;
        this.saldoEfectivo = saldoEfectivo;
        this.planComision = planComision;
        this.fechaCreacion = fechaCreacion;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getHashContrasena() { return hashContrasena; }
    public void setHashContrasena(String hashContrasena) { this.hashContrasena = hashContrasena; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public BigDecimal getSaldoEfectivo() { return saldoEfectivo; }
    public void setSaldoEfectivo(BigDecimal saldoEfectivo) { this.saldoEfectivo = saldoEfectivo; }

    public String getPlanComision() { return planComision; }
    public void setPlanComision(String planComision) { this.planComision = planComision; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }
}