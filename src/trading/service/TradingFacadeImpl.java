package trading.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import trading.util.PasswordUtil;
import trading.market.PriceObserver;
import trading.dao.*;
import trading.exception.*;
import trading.market.MarketSimulator;
import trading.model.*;


/**
 * Patron Facade: implementacion del unico punto de acceso de las pantallas.
 * Junta los DAOs, el hash de contrasenas, las validaciones y los calculos de costos.
 */
public class TradingFacadeImpl implements TradingFacade {

    private final UserDAO userDAO = new UserDAO();
    private final TradingDAO tradingDAO = new TradingDAO();

    // =====================================================================
    //  USUARIOS
    // =====================================================================

    @Override
    public User iniciarSesion(String nombreUsuario, String contrasena) throws ValidationException {
        if (estaVacio(nombreUsuario) || estaVacio(contrasena)) {
            throw new ValidationException("Ingrese usuario y contraseña.");
        }
        try {
            User usuario = userDAO.buscarPorNombreUsuario(nombreUsuario.trim());
            // Mismo mensaje en ambos casos: no se revela si el usuario existe
            if (usuario == null
                    || !PasswordUtil.hashear(contrasena).equals(usuario.getHashContrasena())) {
                throw new ValidationException("Usuario o contraseña incorrectos.");
            }
            return usuario;
        } catch (SQLException e) {
            throw new ValidationException("Error de base de datos: " + e.getMessage());
        }
    }

    @Override
    public User registrar(String nombreUsuario, String contrasena,
                         String nombreCompleto, String planComision) throws ValidationException {
        if (estaVacio(nombreUsuario) || estaVacio(contrasena) || estaVacio(nombreCompleto)) {
            throw new ValidationException("Complete todos los campos.");
        }
        if (contrasena.length() < 6) {
            throw new ValidationException("La contraseña debe tener al menos 6 caracteres.");
        }
        if (!"BASIC".equals(planComision) && !"PREMIUM".equals(planComision)) {
            throw new ValidationException("Seleccione un plan de comisión válido.");
        }
        try {
            if (userDAO.buscarPorNombreUsuario(nombreUsuario.trim()) != null) {
                throw new ValidationException("El nombre de usuario ya existe.");
            }
            int idNuevo = userDAO.insertar(nombreUsuario.trim(), PasswordUtil.hashear(contrasena),
                                           nombreCompleto.trim(), planComision);
            return userDAO.buscarPorId(idNuevo);
        } catch (SQLException e) {
            throw new ValidationException("Error de base de datos: " + e.getMessage());
        }
    }

    // =====================================================================
    //  MERCADO, PORTAFOLIO E HISTORIAL (solo lectura)
    // =====================================================================

    @Override
    public User obtenerUsuario(int idUsuario) {
        try {
            return userDAO.buscarPorId(idUsuario);
        } catch (SQLException e) {
            throw new RuntimeException("Error de base de datos: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Stock> obtenerAcciones() {
        try {
            return tradingDAO.listarAcciones();
        } catch (SQLException e) {
            throw new RuntimeException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Holding> obtenerPortafolio(int idUsuario) {
        try {
            return tradingDAO.listarPortafolio(idUsuario);
        } catch (SQLException e) {
            throw new RuntimeException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> obtenerHistorial(int idUsuario) {
        try {
            return tradingDAO.listarHistorial(idUsuario);
        } catch (SQLException e) {
            throw new RuntimeException("Error de base de datos: " + e.getMessage(), e);
        }
    }

    // =====================================================================
    //  COMPRAR
    // =====================================================================

    @Override
    public Transaction comprar(int idUsuario, String simbolo, int cantidad)
            throws ValidationException, InsufficientFundsException {
        if (cantidad <= 0) {
            throw new ValidationException("La cantidad debe ser mayor a 0.");
        }
        Connection con = DatabaseConnection.getInstancia().conn();
        try {
            // Todo lo que sigue se guarda junto o no se guarda nada
            con.setAutoCommit(false);

            Stock accion = tradingDAO.buscarAccionPorSimbolo(simbolo);
            if (accion == null) {
                throw new ValidationException("La acción " + simbolo + " no existe.");
            }
            User usuario = userDAO.buscarPorId(idUsuario);

            // 1. Costos
            BigDecimal precio = accion.getPrecioActual();
            BigDecimal monto = redondear(precio.multiply(BigDecimal.valueOf(cantidad)));
            BigDecimal comision = calcularComision(usuario.getPlanComision(), monto);
            BigDecimal impuesto = calcularImpuesto(comision);
            BigDecimal total = monto.add(comision).add(impuesto);

            // 2. Validar saldo
            if (usuario.getSaldoEfectivo().compareTo(total) < 0) {
                throw new InsufficientFundsException("Saldo insuficiente: necesitas $" + total
                        + " y tienes $" + usuario.getSaldoEfectivo() + ".");
            }

            // 3. Descontar el dinero
            userDAO.actualizarSaldo(idUsuario, usuario.getSaldoEfectivo().subtract(total));

            // 4. Actualizar el portafolio
            Holding posicion = tradingDAO.buscarHolding(idUsuario, accion.getId());
            if (posicion == null) {
                tradingDAO.insertarHolding(new Holding(idUsuario, accion.getId(), cantidad, precio));
            } else {
                int nuevaCantidad = posicion.getCantidad() + cantidad;
                // Precio promedio = (valor que ya tenia + valor nuevo) / cantidad total
                BigDecimal valorAnterior = posicion.getPrecioPromedioCompra()
                        .multiply(BigDecimal.valueOf(posicion.getCantidad()));
                BigDecimal nuevoPromedio = valorAnterior.add(monto)
                        .divide(BigDecimal.valueOf(nuevaCantidad), 2, RoundingMode.HALF_UP);
                tradingDAO.actualizarHolding(new Holding(idUsuario, accion.getId(), nuevaCantidad, nuevoPromedio));
            }

            // 5. Registrar en el historial
            Transaction t = new Transaction(0, idUsuario, accion.getId(), "BUY", cantidad,
                                            precio, comision, impuesto, total, null);
            tradingDAO.insertarTransaccion(t);

            con.commit();
            return t;
        } catch (ValidationException | InsufficientFundsException e) {
            deshacer(con);
            throw e;
        } catch (SQLException e) {
            deshacer(con);
            throw new ValidationException("Error de base de datos: " + e.getMessage());
        } finally {
            restaurarAutoCommit(con);
        }
    }

    // =====================================================================
    //  VENDER
    // =====================================================================

    @Override
    public Transaction vender(int idUsuario, String simbolo, int cantidad)
            throws ValidationException, InsufficientSharesException {
        if (cantidad <= 0) {
            throw new ValidationException("La cantidad debe ser mayor a 0.");
        }
        Connection con = DatabaseConnection.getInstancia().conn();
        try {
            con.setAutoCommit(false);

            Stock accion = tradingDAO.buscarAccionPorSimbolo(simbolo);
            if (accion == null) {
                throw new ValidationException("La acción " + simbolo + " no existe.");
            }
            User usuario = userDAO.buscarPorId(idUsuario);

            // 1. Validar que tenga suficientes acciones
            Holding posicion = tradingDAO.buscarHolding(idUsuario, accion.getId());
            int cantidadActual = (posicion == null) ? 0 : posicion.getCantidad();
            if (cantidad > cantidadActual) {
                throw new InsufficientSharesException("Solo tienes " + cantidadActual
                        + " acciones de " + simbolo + ".");
            }

            // 2. Costos (en la venta se descuentan del monto)
            BigDecimal precio = accion.getPrecioActual();
            BigDecimal monto = redondear(precio.multiply(BigDecimal.valueOf(cantidad)));
            BigDecimal comision = calcularComision(usuario.getPlanComision(), monto);
            BigDecimal impuesto = calcularImpuesto(comision);
            BigDecimal total = monto.subtract(comision).subtract(impuesto);
            if (total.compareTo(BigDecimal.ZERO) < 0) {
                throw new ValidationException("El monto de la venta no cubre la comisión. Venda más acciones.");
            }

            // 3. Sumar el dinero
            userDAO.actualizarSaldo(idUsuario, usuario.getSaldoEfectivo().add(total));

            // 4. Actualizar el portafolio (el precio promedio no cambia al vender)
            int restante = cantidadActual - cantidad;
            if (restante == 0) {
                tradingDAO.eliminarHolding(idUsuario, accion.getId());
            } else {
                tradingDAO.actualizarHolding(new Holding(idUsuario, accion.getId(), restante,
                                                         posicion.getPrecioPromedioCompra()));
            }

            // 5. Registrar en el historial
            Transaction t = new Transaction(0, idUsuario, accion.getId(), "SELL", cantidad,
                                            precio, comision, impuesto, total, null);
            tradingDAO.insertarTransaccion(t);

            con.commit();
            return t;
        } catch (ValidationException | InsufficientSharesException e) {
            deshacer(con);
            throw e;
        } catch (SQLException e) {
            deshacer(con);
            throw new ValidationException("Error de base de datos: " + e.getMessage());
        } finally {
            restaurarAutoCommit(con);
        }
    }

    // =====================================================================
    //  OBSERVER (se completa en el punto 10, con MarketSimulator)
    // =====================================================================

    @Override
    public void agregarObservador(PriceObserver observador) {
        MarketSimulator.getInstancia().agregarObservador(observador);
    }

    @Override
    public void eliminarObservador(PriceObserver observador) {
        MarketSimulator.getInstancia().eliminarObservador(observador);
     }

    // =====================================================================
    //  CALCULOS TEMPORALES
    //  Se reemplazan por Strategy (Integrante 5) y Decorator (Integrante 4).
    //  Las formulas son las del documento del plan.
    // =====================================================================

    // BASIC: 1% del monto. PREMIUM: $2.00 fijos.
    private BigDecimal calcularComision(String planComision, BigDecimal monto) {
        if ("PREMIUM".equals(planComision)) {
            return new BigDecimal("2.00");
        }
        return redondear(monto.multiply(new BigDecimal("0.01")));
    }

    // IGV: 18% de la comision.
    private BigDecimal calcularImpuesto(BigDecimal comision) {
        return redondear(comision.multiply(new BigDecimal("0.18")));
    }

    // =====================================================================
    //  AYUDANTES
    // =====================================================================

    private BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private boolean estaVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    private void deshacer(Connection con) {
        try {
            con.rollback();
        } catch (SQLException e) {
            System.err.println("No se pudo deshacer la operación: " + e.getMessage());
        }
    }

    private void restaurarAutoCommit(Connection con) {
        try {
            con.setAutoCommit(true);
        } catch (SQLException e) {
            System.err.println("No se pudo restaurar autocommit: " + e.getMessage());
        }
    }
}