package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.builder;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.Interface.UniDigitalInvoiceBuilder;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator.CalculatedItem;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator.InvoiceTotals;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator.InvoiceTotalsCalculator;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator.UniDigitalInvoiceCalculator;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceDetailRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.InvoiceMode;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.factory.BaseInvoiceFactory;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class NoDiscountInvoiceBuilder implements UniDigitalInvoiceBuilder {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final BaseInvoiceFactory baseInvoiceFactory;
    private final InvoiceTotalsCalculator totalsCalculator;
    private final UniDigitalInvoiceCalculator calculator;

    @Override
    public InvoiceMode supports() {
        return InvoiceMode.NO_DISCOUNT;
    }

    @Override
    public UniDigitalInvoiceRequest build(Sale sale, InvoiceRequestContext context) {

        BaseInvoiceData base = baseInvoiceFactory.create(sale, context);
        UniDigitalInvoiceRequest request = base.getRequest();

        List<CalculatedItem> calculatedItems = new ArrayList<>();

        for (SaleItem item : base.getItems()) {

            BigDecimal amount = calculator.calculateItemAmount(item);
            BigDecimal taxAmount = calculator.calculateItemTaxAmount(item);
            BigDecimal totalAmount = amount.add(taxAmount);

            calculatedItems.add(CalculatedItem.builder()
                    .saleItem(item)
                    .originalAmount(amount)
                    .discount(ZERO)
                    .amountAfterDiscount(amount)
                    .taxAmount(taxAmount)
                    .totalAmount(totalAmount)
                    .unitPriceDiscount(ZERO)
                    .build());
        }

        InvoiceTotals totals = totalsCalculator.calculate(calculatedItems);

        // =========================
        // IGTF
        // =========================
        BigDecimal igtfBaseAmount = ZERO;
        BigDecimal igtfAmount = ZERO;
        BigDecimal igtfBaseAmountVES = ZERO;
        BigDecimal igtfAmountVES = ZERO;

        if (context.isApplyIgtf()) {

            igtfBaseAmount =
                    calculator.calculateIgtfBaseAmount(
                            context.getIgtfBaseAmount()
                    );

            igtfAmount =
                    calculator.calculateIgtfAmount(
                            igtfBaseAmount
                    );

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
        }

        // =========================
        // HEADER
        // =========================
        request.setExemptAmount(totals.getExemptAmount());
        request.setTaxBase(totals.getTaxBase());
        request.setSubtotal(totals.getSubtotal());
        request.setDiscount(ZERO);
        request.setSubtotalPlusDiscount(totals.getSubtotalPlusDiscount());
        request.setTaxAmount(totals.getTaxAmount());
        request.setTaxes(totals.getTaxes());
        request.setTotal(totals.getTotal());

        // =========================
        // IGTF SET
        // =========================
        request.setIgtfBaseAmount(igtfBaseAmount);
        request.setIgtfAmount(igtfAmount);
        request.setIgtfBaseAmountVES(igtfBaseAmountVES);
        request.setIgtfAmountVES(igtfAmountVES);

        // =========================
        // GRAND TOTAL (CON IGTF)
        // =========================
        BigDecimal grandTotal =
                totals.getGrandTotal().add(igtfAmount);

        request.setGrandTotal(grandTotal);

        // =========================
        // VES
        // =========================
        request.setExemptAmountVES(calculator.convertToVES(totals.getExemptAmount(), base.getExchangeRate()));
        request.setTaxBaseVES(calculator.convertToVES(totals.getTaxBase(), base.getExchangeRate()));
        request.setSubtotalVES(calculator.convertToVES(totals.getSubtotal(), base.getExchangeRate()));
        request.setDiscountVES(ZERO);
        request.setSubtotalPlusDiscountVES(calculator.convertToVES(totals.getSubtotalPlusDiscount(), base.getExchangeRate()));
        request.setTaxAmountVES(calculator.convertToVES(totals.getTaxAmount(), base.getExchangeRate()));
        request.setTaxesVES(calculator.convertToVES(totals.getTaxes(), base.getExchangeRate()));
        request.setTotalVES(calculator.convertToVES(totals.getTotal(), base.getExchangeRate()));
        request.setGrandTotalVES(calculator.convertToVES(grandTotal, base.getExchangeRate()));

        // =========================
        // DETAILS
        // =========================
        request.setDetails(calculatedItems.stream()
                .map(this::mapDetail)
                .toList());

        return request;
    }

    private UniDigitalInvoiceDetailRequest mapDetail(CalculatedItem item) {
        SaleItem saleItem = item.getSaleItem();

        UniDigitalInvoiceDetailRequest detail = new UniDigitalInvoiceDetailRequest();
        //detail.setDescription(saleItem.getProduct().getName());
        SaleItem saleItem_ = item.getSaleItem();
        detail.setDescription(
                saleItem_.getProduct().getName()
                        + " ("
                        /*+ saleItem_.getProduct().getCode()
                        + "-"*/
                        + "SKU: "
                        + saleItem_.getVariant().getSku()
                        + ")"
        );
        detail.setQuantity(saleItem.getQuantity());
        detail.setUnitPrice(saleItem.getUnitPrice());
        detail.setAmount(item.getOriginalAmount());
        detail.setDiscount(ZERO);
        detail.setAmountPlusDiscount(item.getAmountAfterDiscount());
        detail.setTaxAmount(item.getTaxAmount());
        detail.setTaxPercent(calculator.getTaxPercentFromItem(saleItem));
        detail.setTaxCode(saleItem.getVariant().getTaxCode());
        detail.setIsExempt(calculator.isExempt(saleItem));
        detail.setOperationCode("C001");
        detail.setTotalAmount(item.getTotalAmount());
        detail.setProductType(1);

        return detail;
    }
}