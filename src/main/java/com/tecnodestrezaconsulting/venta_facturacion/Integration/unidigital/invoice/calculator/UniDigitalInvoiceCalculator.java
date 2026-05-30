package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.service.TaxConfigService;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;


import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.TaxCode;

import java.util.Comparator;


@Component
public class UniDigitalInvoiceCalculator {

    private static final int SCALE = 6;

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    //private static final BigDecimal IGTF_PERCENTAGE = new BigDecimal("3");
    private final TaxConfigService taxConfigService;

    public UniDigitalInvoiceCalculator(TaxConfigService taxConfigService) {
        this.taxConfigService = taxConfigService;
    }

    public BigDecimal calculateSubtotal(List<SaleItem> items) {
        return items.stream()
                .map(this::calculateItemAmount)
                .reduce(ZERO, BigDecimal::add)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateExemptAmount(List<SaleItem> items) {
        return items.stream()
                .filter(this::isExempt)
                .map(this::calculateItemAmount)
                .reduce(ZERO, BigDecimal::add)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTaxBase(List<SaleItem> items) {
        return items.stream()
                .filter(item -> !isExempt(item))
                .map(this::calculateItemAmount)
                .reduce(ZERO, BigDecimal::add)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateSubtotalPlusDiscount(BigDecimal subtotal, BigDecimal discount) {
        BigDecimal safeSubtotal = safe(subtotal);
        BigDecimal safeDiscount = safe(discount);

        if (safeDiscount.compareTo(safeSubtotal) > 0) {
            throw new IllegalArgumentException("DISCOUNT_CANNOT_BE_GREATER_THAN_SUBTOTAL");
        }

        return safeSubtotal
                .subtract(safeDiscount)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTaxAmount(List<SaleItem> items) {
        return items.stream()
                .map(this::calculateItemTaxAmount)
                .reduce(ZERO, BigDecimal::add)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTaxes(List<SaleItem> items) {
        return calculateTaxAmount(items);
    }

    public BigDecimal calculateTaxPercent(List<SaleItem> items) {
        return items.stream()
                .map(this::getTaxPercentFromItem)
                .max(Comparator.naturalOrder())
                .orElse(ZERO)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal getGeneralTaxPercent() {
        return TaxCode.G.getPercent();
    }

    public BigDecimal getReducedTaxPercent() {
        return TaxCode.R.getPercent();
    }

    public BigDecimal getSumptuaryTaxPercent() {
        return new BigDecimal("31");
    }



    public BigDecimal getIgtfPercentage() {
        return taxConfigService.getIgtfPercentage();
    }

    public BigDecimal calculateTotal(BigDecimal subtotalPlusDiscount, BigDecimal taxes) {
        return safe(subtotalPlusDiscount)
                .add(safe(taxes))
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateGrandTotal(BigDecimal total) {
        return safe(total).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal convertToVES(BigDecimal amount, BigDecimal exchangeRate) {
        BigDecimal safeAmount = safe(amount);
        BigDecimal safeRate = safe(exchangeRate);

        if (safeRate.compareTo(ZERO) <= 0) {
            throw new IllegalArgumentException("EXCHANGE_RATE_MUST_BE_GREATER_THAN_ZERO");
        }

        return safeAmount
                .multiply(safeRate)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateTaxBaseVES(BigDecimal taxBase, BigDecimal exchangeRate) {
        return convertToVES(taxBase, exchangeRate);
    }

    public BigDecimal calculateSubtotalVES(BigDecimal subtotal, BigDecimal exchangeRate) {
        return convertToVES(subtotal, exchangeRate);
    }

    public BigDecimal calculateDiscountVES(BigDecimal discount, BigDecimal exchangeRate) {
        return convertToVES(discount, exchangeRate);
    }

    public BigDecimal calculateSubtotalPlusDiscountVES(BigDecimal subtotalPlusDiscount, BigDecimal exchangeRate) {
        return convertToVES(subtotalPlusDiscount, exchangeRate);
    }

    public BigDecimal calculateTaxAmountVES(BigDecimal taxAmount, BigDecimal exchangeRate) {
        return convertToVES(taxAmount, exchangeRate);
    }

    public BigDecimal calculateTaxesVES(BigDecimal taxes, BigDecimal exchangeRate) {
        return convertToVES(taxes, exchangeRate);
    }

    public BigDecimal calculateTotalVES(BigDecimal total, BigDecimal exchangeRate) {
        return convertToVES(total, exchangeRate);
    }

    public BigDecimal calculateGrandTotalVES(BigDecimal grandTotal, BigDecimal exchangeRate) {
        return convertToVES(grandTotal, exchangeRate);
    }


    // =====================================================
// 🔥 IGTF VES
// =====================================================

    public BigDecimal calculateIgtfBaseAmountVES(
            BigDecimal igtfBaseAmount,
            BigDecimal exchangeRate
    ) {

        return convertToVES(
                igtfBaseAmount,
                exchangeRate
        );
    }

    public BigDecimal calculateIgtfAmountVES(
            BigDecimal igtfAmount,
            BigDecimal exchangeRate
    ) {

        return convertToVES(
                igtfAmount,
                exchangeRate
        );
    }


    public BigDecimal calculateItemAmount(SaleItem item) {
        requireItem(item);

        return safe(item.getUnitPrice())
                .multiply(safe(item.getQuantity()))
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateItemTaxAmount(SaleItem item) {
        BigDecimal amount = calculateItemAmount(item);
        BigDecimal rate = getRateFromItem(item);

        return amount
                .multiply(rate)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateItemAmountPlusDiscount(SaleItem item) {
        return calculateItemAmount(item);
    }

    public BigDecimal calculateItemTotalAmount(SaleItem item) {
        return calculateItemAmount(item)
                .add(calculateItemTaxAmount(item))
                .setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal getRateFromItem(SaleItem item) {
        requireItem(item);
        return getRateFromTaxCode(resolveTaxCode(item));
    }

    public BigDecimal getRateFromTaxCode(String taxCode) {
        return TaxCode.fromCode(taxCode).getRate();
    }

    public BigDecimal getTaxPercentFromItem(SaleItem item) {
        requireItem(item);
        return getTaxPercentFromCode(resolveTaxCode(item));
    }

    public BigDecimal getTaxPercentFromCode(String taxCode) {
        return TaxCode.fromCode(taxCode).getPercent();
    }

    public boolean isExempt(SaleItem item) {
        return TaxCode.fromCode(resolveTaxCode(item)) == TaxCode.E;
    }

    private String resolveTaxCode(SaleItem item) {
        requireItem(item);

        if (item.getVariant() == null || item.getVariant().getTaxCode() == null) {
            throw new IllegalArgumentException("SALE_ITEM_TAX_CODE_REQUIRED");
        }

        return item.getVariant().getTaxCode();
    }

    private void requireItem(SaleItem item) {
        if (item == null) {
            throw new IllegalArgumentException("SALE_ITEM_REQUIRED");
        }
        if (item.getQuantity() == null) {
            throw new IllegalArgumentException("SALE_ITEM_QUANTITY_REQUIRED");
        }
        if (item.getUnitPrice() == null) {
            throw new IllegalArgumentException("SALE_ITEM_UNIT_PRICE_REQUIRED");
        }
        if (item.getProduct() == null) {
            throw new IllegalArgumentException("SALE_ITEM_PRODUCT_REQUIRED");
        }
        if (item.getVariant() == null) {
            throw new IllegalArgumentException("SALE_ITEM_VARIANT_REQUIRED");
        }
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? ZERO : value;
    }

    public BigDecimal calculateIgtfBaseAmount(BigDecimal total) {

        return safe(total)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }


    public BigDecimal calculateIgtfAmount(BigDecimal baseAmount) {

        BigDecimal percentage = getIgtfPercentage();

        return safe(baseAmount)
                .multiply(percentage)
                .setScale(SCALE, RoundingMode.HALF_UP);
    }
}