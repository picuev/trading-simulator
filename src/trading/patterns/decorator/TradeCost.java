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

public interface TradeCost {
    BigDecimal getMontoBase();
    BigDecimal getComision();
    BigDecimal getImpuesto();
}