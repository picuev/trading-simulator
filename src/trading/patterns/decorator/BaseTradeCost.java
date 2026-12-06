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

public class BaseTradeCost implements TradeCost {
    private final BigDecimal monto;

    public BaseTradeCost(BigDecimal monto) {
        this.monto = monto;
    }

    @Override
    public BigDecimal getMontoBase() {
        return monto;
    }

    @Override
    public BigDecimal getComision() {
        return new BigDecimal("0.00");
    }

    @Override
    public BigDecimal getImpuesto() {
        return new BigDecimal("0.00");
    }
}
