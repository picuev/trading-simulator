/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package trading.patterns.decorator;

/**
 *
 * @author abrah
 */
import java.math.BigDecimal;
import trading.patterns.strategy.CommissionStrategy;

public class CommissionDecorator implements TradeCost {
    private final TradeCost envuelto;
    private final CommissionStrategy estrategia;

    public CommissionDecorator(TradeCost envuelto, CommissionStrategy estrategia) {
        this.envuelto = envuelto;
        this.estrategia = estrategia;
    }

    @Override
    public BigDecimal getMontoBase() {
        return envuelto.getMontoBase();
    }

    @Override
    public BigDecimal getComision() {
        return envuelto.getComision().add(estrategia.calcular(envuelto.getMontoBase()));
    }

    @Override
    public BigDecimal getImpuesto() {
        return envuelto.getImpuesto();
    }
}