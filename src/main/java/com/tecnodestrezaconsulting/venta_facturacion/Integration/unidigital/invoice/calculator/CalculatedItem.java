package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator;

import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class CalculatedItem {

    /*
     * Item original SIN descuento.
     * Ej: 10.00
     */
    private final BigDecimal originalAmount;

    /*
     * Descuento SOLO para ITEM_DISCOUNT.
     * En GLOBAL_DISCOUNT debe ir en ZERO.
     */
    private final BigDecimal discount;

    /*
     * Monto luego del descuento.
     *
     * ITEM_DISCOUNT:
     *  amount - itemDiscount
     *
     * GLOBAL_DISCOUNT:
     *  debe quedar IGUAL al original
     *  porque UniDigital NO acepta
     *  descuento distribuido en detalles.
     */
    private final BigDecimal amountAfterDiscount;

    /*
     * IVA del item.
     */
    private final BigDecimal taxAmount;

    /*
     * amountAfterDiscount + taxAmount
     */
    private final BigDecimal totalAmount;

    /*
     * SOLO para ITEM_DISCOUNT.
     */
    private final BigDecimal unitPriceDiscount;

    /*
     * Referencia al item original.
     */
    private final SaleItem saleItem;
}