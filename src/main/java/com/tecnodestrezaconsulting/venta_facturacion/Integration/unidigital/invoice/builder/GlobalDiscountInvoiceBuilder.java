package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.builder;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.Interface.UniDigitalInvoiceBuilder;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator.UniDigitalInvoiceCalculator;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceDetailRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.InvoiceMode;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.factory.BaseInvoiceFactory;
import com.tecnodestrezaconsulting.venta_facturacion.models.ProductVariant;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.ProductVariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GlobalDiscountInvoiceBuilder implements UniDigitalInvoiceBuilder {

    private static final int SCALE = 6;
    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final BaseInvoiceFactory baseInvoiceFactory;
    private final UniDigitalInvoiceCalculator calculator;
    private final ProductVariantRepository productVariantRepository;

    @Override
    public InvoiceMode supports() {
        return InvoiceMode.GLOBAL_DISCOUNT;
    }

    @Override
    public UniDigitalInvoiceRequest build(
            Sale sale,
            InvoiceRequestContext context
    ) {

        BaseInvoiceData base = baseInvoiceFactory.create(sale, context);

        UniDigitalInvoiceRequest request = base.getRequest();

        List<SaleItem> items = base.getItems();

        BigDecimal globalDiscount = safe(context.getGlobalDiscount())
                .setScale(SCALE, RoundingMode.HALF_UP);

        BigDecimal grossSubtotal = ZERO;

        List<BigDecimal> grossAmounts = new ArrayList<>();

        // =========================
        // 1. SUBTOTAL BRUTO
        // =========================

        for (SaleItem item : items) {

            BigDecimal grossAmount =
                    calculator.calculateItemAmount(item)
                            .setScale(SCALE, RoundingMode.HALF_UP);

            grossAmounts.add(grossAmount);

            grossSubtotal =
                    grossSubtotal.add(grossAmount);
        }

        grossSubtotal =
                grossSubtotal.setScale(SCALE, RoundingMode.HALF_UP);

        if (globalDiscount.compareTo(grossSubtotal) > 0) {
            throw new IllegalArgumentException(
                    "GLOBAL_DISCOUNT_CANNOT_BE_GREATER_THAN_SUBTOTAL"
            );
        }

        // =========================
        // 2. DESCUENTO PROPORCIONAL
        // =========================

        List<BigDecimal> allocatedDiscounts =
                distributeGlobalDiscount(
                        grossAmounts,
                        globalDiscount
                );

        // =========================
        // 3. HEADER NETO
        // =========================

        BigDecimal taxBase = ZERO;
        BigDecimal exemptAmount = ZERO;
        BigDecimal taxAmount = ZERO;

        // =========================
        // 4. DETAILS
        // =========================

        List<UniDigitalInvoiceDetailRequest> details =
                new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {

            SaleItem item = items.get(i);

            BigDecimal grossAmount =
                    grossAmounts.get(i);

            BigDecimal allocatedDiscount =
                    allocatedDiscounts.get(i);

            BigDecimal adjustedBase =
                    grossAmount.subtract(allocatedDiscount)
                            .setScale(SCALE, RoundingMode.HALF_UP);

            BigDecimal originalTax =
                    calculator.calculateItemTaxAmount(item)
                            .setScale(SCALE, RoundingMode.HALF_UP);

            BigDecimal originalTotal =
                    grossAmount.add(originalTax)
                            .setScale(SCALE, RoundingMode.HALF_UP);

            if (calculator.isExempt(item)) {

                exemptAmount =
                        exemptAmount.add(adjustedBase);

            } else {

                taxBase =
                        taxBase.add(adjustedBase);

                BigDecimal adjustedTax =
                        adjustedBase.multiply(
                                        calculator.getRateFromItem(item)
                                )
                                .setScale(SCALE, RoundingMode.HALF_UP);

                taxAmount =
                        taxAmount.add(adjustedTax);
            }

            // =========================
            // DETAIL BRUTO
            // =========================

            UniDigitalInvoiceDetailRequest detail =
                    new UniDigitalInvoiceDetailRequest();

            /*detail.setDescription(
                    item.getProduct().getName()
            );*/


            detail.setDescription(
                    item.getProduct().getName()
                            + " ("
                            /*+ item.getProduct().getCode()
                            + "-"*/
                            + "SKU: "
                            + item.getVariant().getSku()
                            + ")"
            );

            detail.setQuantity(item.getQuantity());

            detail.setUnitPrice(item.getUnitPrice());

            // 🔥 BRUTO
            detail.setAmount(grossAmount);

            // 🔥 SIN DESCUENTO EN DETAIL
            detail.setDiscount(ZERO);
            detail.setUnitPriceDiscount(ZERO);

            // 🔥 BRUTO
            detail.setAmountPlusDiscount(grossAmount);

            // 🔥 IMPUESTO ORIGINAL
            detail.setTaxAmount(originalTax);

            detail.setTaxPercent(
                    calculator.getTaxPercentFromItem(item)
            );

            detail.setTaxCode(
                    item.getVariant().getTaxCode()
            );

            detail.setIsExempt(
                    calculator.isExempt(item)
            );

            //detail.setOperationCode("C001");

            detail.setOperationCode(item.getProduct().getCode());

            // 🔥 TOTAL ORIGINAL
            detail.setTotalAmount(originalTotal);

            detail.setProductType(1);

            details.add(detail);
        }

        // =========================
        // 5. TOTALES NETOS
        // =========================

        taxBase =
                taxBase.setScale(SCALE, RoundingMode.HALF_UP);

        exemptAmount =
                exemptAmount.setScale(SCALE, RoundingMode.HALF_UP);

        taxAmount =
                taxAmount.setScale(SCALE, RoundingMode.HALF_UP);

        BigDecimal subtotalPlusDiscount =
                grossSubtotal.subtract(globalDiscount)
                        .setScale(SCALE, RoundingMode.HALF_UP);

        BigDecimal total =
                subtotalPlusDiscount.add(taxAmount)
                        .setScale(SCALE, RoundingMode.HALF_UP);

        // ===================================
        // IGTF
        // ===================================

        BigDecimal igtfBaseAmount = ZERO;
        BigDecimal igtfAmount = ZERO;
        BigDecimal igtfBaseAmountVES = ZERO;
        BigDecimal igtfAmountVES = ZERO;

        if (context.isApplyIgtf()) {

            System.out.println("========== IGTF DEBUG START ==========");
            System.out.println("context.igtfBaseAmount (raw input): " + context.getIgtfBaseAmount());
            System.out.println("exchangeRate: " + base.getExchangeRate());

            igtfBaseAmount =
                    calculator.calculateIgtfBaseAmount(
                            context.getIgtfBaseAmount()
                    );

            System.out.println("igtfBaseAmount (normalized): " + igtfBaseAmount);

            igtfAmount =
                    calculator.calculateIgtfAmount(
                            igtfBaseAmount
                    );

            System.out.println("igtfAmount (calculated): " + igtfAmount);

            igtfBaseAmountVES =
                    calculator.calculateIgtfBaseAmountVES(
                            igtfBaseAmount,
                            base.getExchangeRate()
                    );

            igtfAmountVES =
                    calculator.calculateIgtfAmountVES(
                            igtfAmount,
                            base.getExchangeRate()
                    );

            System.out.println("igtfAmountVES: " + igtfAmountVES);

            System.out.println("========== IGTF DEBUG END ==========");
        }

        // =========================
        // HEADER FINAL
        // =========================

        request.setExemptAmount(exemptAmount);

        request.setTaxBase(taxBase);

        // 🔥 CLAVE FINAL
        request.setSubtotal(subtotalPlusDiscount);

        request.setDiscount(globalDiscount);

        request.setSubtotalPlusDiscount(subtotalPlusDiscount);

        request.setTaxAmount(taxAmount);

        request.setTaxes(taxAmount);

        request.setTotal(total);
        // =============================
        // SETEAR ITGF
        // =============================

        request.setIgtfBaseAmount(igtfBaseAmount);

        request.setIgtfAmount(igtfAmount);

        request.setIgtfBaseAmountVES(igtfBaseAmountVES);

        request.setIgtfAmountVES(igtfAmountVES);

        // ============================


        BigDecimal grandTotal =
                total.add(igtfAmount)
                        .setScale(SCALE, RoundingMode.HALF_UP);

        request.setGrandTotal(grandTotal);

        // =========================
        // VES
        // =========================

        request.setExemptAmountVES(
                toVES(exemptAmount, base)
        );

        request.setTaxBaseVES(
                toVES(taxBase, base)
        );

        // 🔥 CLAVE FINAL
        request.setSubtotalVES(
                toVES(subtotalPlusDiscount, base)
        );

        request.setDiscountVES(
                toVES(globalDiscount, base)
        );

        request.setSubtotalPlusDiscountVES(
                toVES(subtotalPlusDiscount, base)
        );

        request.setTaxAmountVES(
                toVES(taxAmount, base)
        );

        request.setTaxesVES(
                toVES(taxAmount, base)
        );

        request.setTotalVES(
                toVES(total, base)
        );

        BigDecimal grandTotalVES =
                toVES(grandTotal, base);

        request.setGrandTotalVES(grandTotalVES);

        request.setDetails(details);

        return request;
    }

    private List<BigDecimal> distributeGlobalDiscount(
            List<BigDecimal> grossAmounts,
            BigDecimal globalDiscount
    ) {

        List<BigDecimal> result = new ArrayList<>();

        BigDecimal subtotal =
                grossAmounts.stream()
                        .reduce(ZERO, BigDecimal::add);

        BigDecimal allocatedSoFar = ZERO;

        for (int i = 0; i < grossAmounts.size(); i++) {

            BigDecimal amount = grossAmounts.get(i);

            BigDecimal allocated;

            if (i == grossAmounts.size() - 1) {

                allocated =
                        globalDiscount.subtract(allocatedSoFar);

            } else {

                allocated =
                        amount.multiply(globalDiscount)
                                .divide(
                                        subtotal,
                                        SCALE,
                                        RoundingMode.HALF_UP
                                );

                allocatedSoFar =
                        allocatedSoFar.add(allocated);
            }

            result.add(
                    allocated.setScale(
                            SCALE,
                            RoundingMode.HALF_UP
                    )
            );
        }

        return result;
    }

    private BigDecimal toVES(
            BigDecimal value,
            BaseInvoiceData base
    ) {
        return calculator.convertToVES(
                value,
                base.getExchangeRate()
        );
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? ZERO : value;
    }
}