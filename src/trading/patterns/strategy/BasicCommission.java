/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package trading.patterns.strategy;

/**
 *
 * @author abrah
 */

import java.math.BigDecimal;
import java.math.RoundingMode;


public class BasicCommission implements CommissionStrategy {
    private static final BigDecimal PORCENTAJE = new BigDecimal("0.01");

    @Override
    public BigDecimal calcular(BigDecimal monto) {
        return monto.multiply(PORCENTAJE).setScale(2, RoundingMode.HALF_UP);
    }
}