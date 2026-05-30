package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator;

import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class InvoiceTotalsCalculator {

    private static final int SCALE = 6;
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final UniDigitalInvoiceCalculator calculator;

    public InvoiceTotalsCalculator(UniDigitalInvoiceCalculator calculator) {
        this.calculator = calculator;
    }

    public InvoiceTotals calculate(List<CalculatedItem> items) {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("CALCULATED_ITEMS_REQUIRED");
        }

        BigDecimal subtotal = ZERO;
        BigDecimal discount = ZERO;
        BigDecimal exemptAmount = ZERO;
        BigDecimal taxBase = ZERO;
        BigDecimal taxAmount = ZERO;

        for (CalculatedItem item : items) {

            BigDecimal afterDiscount = safe(item.getAmountAfterDiscount());

            subtotal = subtotal.add(afterDiscount);
            discount = discount.add(safe(item.getDiscount()));
            taxAmount = taxAmount.add(safe(item.getTaxAmount()));

            SaleItem saleItem = item.getSaleItem();

            if (Boolean.TRUE.equals(calculator.isExempt(saleItem))) {
                exemptAmount = exemptAmount.add(afterDiscount);
            } else {
                taxBase = taxBase.add(afterDiscount);
            }
        }

        subtotal = subtotal.setScale(SCALE, RoundingMode.HALF_UP);
        discount = discount.setScale(SCALE, RoundingMode.HALF_UP);
        exemptAmount = exemptAmount.setScale(SCALE, RoundingMode.HALF_UP);
        taxBase = taxBase.setScale(SCALE, RoundingMode.HALF_UP);
        taxAmount = taxAmount.setScale(SCALE, RoundingMode.HALF_UP);

        BigDecimal total = subtotal.add(taxAmount).setScale(SCALE, RoundingMode.HALF_UP);

        return InvoiceTotals.builder()
                .subtotal(subtotal)
                .subtotalPlusDiscount(subtotal)
                .discount(discount)
                .exemptAmount(exemptAmount)
                .taxBase(taxBase)
                .taxAmount(taxAmount)
                .taxes(taxAmount)
                .total(total)
                .grandTotal(total)
                .build();
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? ZERO : value;
    }
}