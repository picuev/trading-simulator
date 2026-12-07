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
import java.math.RoundingMode;

public class TaxDecorator implements TradeCost {
    private static final BigDecimal IGV = new BigDecimal("0.18");
    private final TradeCost envuelto;

    public TaxDecorator(TradeCost envuelto) {
        this.envuelto = envuelto;
    }

    @Override
    public BigDecimal getMontoBase() {
        return envuelto.getMontoBase();
    }

    @Override
    public BigDecimal getComision() {
        return envuelto.getComision();
    }

    @Override
    public BigDecimal getImpuesto() {
    BigDecimal igv = envuelto.getComision().multiply(IGV).setScale(2, RoundingMode.HALF_UP);
    return envuelto.getImpuesto().add(igv);
    }
}
