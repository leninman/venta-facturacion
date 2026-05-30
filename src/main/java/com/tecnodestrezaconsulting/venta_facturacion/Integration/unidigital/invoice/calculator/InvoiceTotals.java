package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class InvoiceTotals {

    /*
     * Subtotal ORIGINAL.
     * SIN descuentos.
     */
    private final BigDecimal subtotal;

    /*
     * subtotal - descuentos.
     */
    private final BigDecimal subtotalPlusDiscount;

    /*
     * Descuento total factura.
     */
    private final BigDecimal discount;

    /*
     * Monto exento.
     */
    private final BigDecimal exemptAmount;

    /*
     * Base general 16%.
     */
    private final BigDecimal taxBase;

    /*
     * Base tasa reducida.
     */
    private final BigDecimal taxBaseReduced;

    /*
     * Base tasa suntuario.
     */
    private final BigDecimal taxBaseSumptuary;

    /*
     * Base tasa 0%.
     */
    private final BigDecimal taxBaseZero;

    /*
     * IVA total.
     */
    private final BigDecimal taxAmount;

    /*
     * Impuestos totales.
     */
    private final BigDecimal taxes;

    /*
     * subtotalPlusDiscount + taxes
     */
    private final BigDecimal total;

    /*
     * Total final.
     */
    private final BigDecimal grandTotal;
}