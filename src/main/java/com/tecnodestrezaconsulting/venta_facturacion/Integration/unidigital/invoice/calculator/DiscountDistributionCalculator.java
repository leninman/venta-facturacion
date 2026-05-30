package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator;

import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
public class DiscountDistributionCalculator {

    private static final int SCALE = 6;

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final UniDigitalInvoiceCalculator calculator;

    public DiscountDistributionCalculator(
            UniDigitalInvoiceCalculator calculator
    ) {
        this.calculator = calculator;
    }

    public List<CalculatedItem> distributeGlobalDiscount(
            List<SaleItem> items,
            BigDecimal globalDiscount
    ) {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("SALE_ITEMS_REQUIRED");
        }

        BigDecimal safeDiscount =
                globalDiscount == null
                        ? ZERO
                        : globalDiscount;

        BigDecimal subtotal = items.stream()
                .map(calculator::calculateItemAmount)
                .reduce(ZERO, BigDecimal::add)
                .setScale(SCALE, RoundingMode.HALF_UP);

        if (safeDiscount.compareTo(subtotal) > 0) {
            throw new IllegalArgumentException(
                    "DISCOUNT_CANNOT_BE_GREATER_THAN_SUBTOTAL"
            );
        }

        List<CalculatedItem> calculatedItems = new ArrayList<>();

        BigDecimal accumulatedDiscount = ZERO;

        for (int i = 0; i < items.size(); i++) {

            SaleItem item = items.get(i);

            BigDecimal originalAmount =
                    calculator.calculateItemAmount(item);

            BigDecimal proportionalDiscount;

            /*
             * Último item absorbe diferencia
             * para evitar descuadres por redondeo.
             */
            if (i == items.size() - 1) {

                proportionalDiscount =
                        safeDiscount.subtract(accumulatedDiscount);

            } else {

                proportionalDiscount =
                        originalAmount
                                .multiply(safeDiscount)
                                .divide(subtotal, SCALE, RoundingMode.HALF_UP);

                accumulatedDiscount =
                        accumulatedDiscount.add(proportionalDiscount);
            }

            BigDecimal amountAfterDiscount =
                    originalAmount
                            .subtract(proportionalDiscount)
                            .setScale(SCALE, RoundingMode.HALF_UP);

            BigDecimal taxRate =
                    calculator.getRateFromItem(item);

            BigDecimal taxAmount =
                    amountAfterDiscount
                            .multiply(taxRate)
                            .setScale(SCALE, RoundingMode.HALF_UP);

            BigDecimal totalAmount =
                    amountAfterDiscount
                            .add(taxAmount)
                            .setScale(SCALE, RoundingMode.HALF_UP);

            calculatedItems.add(
                    CalculatedItem.builder()
                            .saleItem(item)
                            .originalAmount(originalAmount)
                            .discount(proportionalDiscount)
                            .amountAfterDiscount(amountAfterDiscount)
                            .taxAmount(taxAmount)
                            .totalAmount(totalAmount)
                            .unitPriceDiscount(ZERO)
                            .build()
            );
        }

        return calculatedItems;
    }
}
