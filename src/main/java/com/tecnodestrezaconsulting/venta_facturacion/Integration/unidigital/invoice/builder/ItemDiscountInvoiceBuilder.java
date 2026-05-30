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
import com.tecnodestrezaconsulting.venta_facturacion.models.Product;
import com.tecnodestrezaconsulting.venta_facturacion.models.ProductVariant;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.ProductRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.ProductVariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class ItemDiscountInvoiceBuilder implements UniDigitalInvoiceBuilder {

    private static final int SCALE = 6;

    private final BaseInvoiceFactory baseInvoiceFactory;
    private final InvoiceTotalsCalculator totalsCalculator;
    private final UniDigitalInvoiceCalculator calculator;
    private final ProductVariantRepository productVariantRepository;
    private final ProductRepository productRepository;


    @Override
    public InvoiceMode supports() {
        return InvoiceMode.ITEM_DISCOUNT;
    }

    @Override
    public UniDigitalInvoiceRequest build(Sale sale, InvoiceRequestContext context) {

        BaseInvoiceData base = baseInvoiceFactory.create(sale, context);
        UniDigitalInvoiceRequest request = base.getRequest();

        Map<Integer, BigDecimal> discounts = context.getItemDiscountsByIndex();

        List<CalculatedItem> calculatedItems = new ArrayList<>();

        for (int i = 0; i < base.getItems().size(); i++) {

            SaleItem item = base.getItems().get(i);

            BigDecimal amount = calculator.calculateItemAmount(item);
            BigDecimal itemDiscount = discounts.getOrDefault(i, BigDecimal.ZERO);

            if (itemDiscount.compareTo(amount) > 0) {
                throw new IllegalArgumentException("ITEM_DISCOUNT_CANNOT_BE_GREATER_THAN_AMOUNT");
            }

            BigDecimal amountAfterDiscount = amount.subtract(itemDiscount);

            BigDecimal taxAmount = amountAfterDiscount
                    .multiply(calculator.getRateFromItem(item))
                    .setScale(SCALE, RoundingMode.HALF_UP);

            BigDecimal totalAmount = amountAfterDiscount.add(taxAmount).setScale(SCALE, RoundingMode.HALF_UP);

            BigDecimal unitPriceDiscount = itemDiscount.divide(
                    item.getQuantity(),
                    SCALE,
                    RoundingMode.HALF_UP
            );

            calculatedItems.add(CalculatedItem.builder()
                    .saleItem(item)
                    .originalAmount(amount)
                    .discount(itemDiscount)
                    .amountAfterDiscount(amountAfterDiscount)
                    .taxAmount(taxAmount)
                    .totalAmount(totalAmount)
                    .unitPriceDiscount(unitPriceDiscount)
                    .build());
        }

        InvoiceTotals totals = totalsCalculator.calculate(calculatedItems);

        // =====================================
// IGTF
// =====================================
        BigDecimal igtfBaseAmount = BigDecimal.ZERO;
        BigDecimal igtfAmount = BigDecimal.ZERO;
        BigDecimal igtfBaseAmountVES = BigDecimal.ZERO;
        BigDecimal igtfAmountVES = BigDecimal.ZERO;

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

        request.setExemptAmount(totals.getExemptAmount());
        request.setTaxBase(totals.getTaxBase());
        request.setSubtotal(totals.getSubtotal());
        request.setDiscount(BigDecimal.ZERO);
        request.setSubtotalPlusDiscount(totals.getSubtotalPlusDiscount());
        request.setTaxAmount(totals.getTaxAmount());
        request.setTaxes(totals.getTaxes());
        request.setTotal(totals.getTotal());
        //request.setGrandTotal(totals.getGrandTotal());

        BigDecimal grandTotal =
                totals.getGrandTotal().add(igtfAmount)
                        .setScale(SCALE, RoundingMode.HALF_UP);

        request.setGrandTotal(grandTotal);

        request.setExemptAmountVES(calculator.convertToVES(totals.getExemptAmount(), base.getExchangeRate()));
        request.setTaxBaseVES(calculator.convertToVES(totals.getTaxBase(), base.getExchangeRate()));
        request.setSubtotalVES(calculator.convertToVES(totals.getSubtotal(), base.getExchangeRate()));
        request.setDiscountVES(BigDecimal.ZERO);
        request.setSubtotalPlusDiscountVES(calculator.convertToVES(totals.getSubtotalPlusDiscount(), base.getExchangeRate()));
        request.setTaxAmountVES(calculator.convertToVES(totals.getTaxAmount(), base.getExchangeRate()));
        request.setTaxesVES(calculator.convertToVES(totals.getTaxes(), base.getExchangeRate()));
        request.setTotalVES(calculator.convertToVES(totals.getTotal(), base.getExchangeRate()));
        //request.setGrandTotalVES(calculator.convertToVES(totals.getGrandTotal(), base.getExchangeRate()));

        request.setGrandTotalVES(
                calculator.convertToVES(grandTotal, base.getExchangeRate())
        );

        request.setIgtfBaseAmount(igtfBaseAmount);
        request.setIgtfAmount(igtfAmount);
        request.setIgtfBaseAmountVES(igtfBaseAmountVES);
        request.setIgtfAmountVES(igtfAmountVES);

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
        detail.setDiscount(item.getDiscount());
        detail.setUnitPriceDiscount(item.getUnitPriceDiscount());
        detail.setAmountPlusDiscount(item.getAmountAfterDiscount());
        detail.setTaxAmount(item.getTaxAmount());
        detail.setTaxPercent(calculator.getTaxPercentFromItem(saleItem));
        detail.setTaxCode(saleItem.getVariant().getTaxCode());
        detail.setIsExempt(calculator.isExempt(saleItem));
        //detail.setOperationCode("C001");
        detail.setOperationCode(saleItem_.getProduct().getCode());
        detail.setTotalAmount(item.getTotalAmount());
        detail.setProductType(1);

        return detail;
    }
}