/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package trading.patterns.strategy;

/**
 *
 * @author abrah
 */

import java.math.BigDecimal;


public interface CommissionStrategy {
    BigDecimal calcular(BigDecimal monto);
}