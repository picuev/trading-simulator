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

public class PremiumCommission implements CommissionStrategy {
    private static final BigDecimal COMISION_FIJA = new BigDecimal("2.00");

    @Override
    public BigDecimal calcular(BigDecimal monto) {
        return COMISION_FIJA;
    }
}
