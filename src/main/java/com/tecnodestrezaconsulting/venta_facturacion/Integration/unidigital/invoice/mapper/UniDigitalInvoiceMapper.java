package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.mapper;

//import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.services.CommercialOfficeResolverService;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.services.CommercialOfficeResolverService;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator.UniDigitalInvoiceCalculator;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceDetailRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.UniDigitalDocumentType;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.models.ExchangeRate;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.repositories.ExchangeRateRepository;
import com.tecnodestrezaconsulting.venta_facturacion.models.Customer;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleItem;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/*@Component
public class UniDigitalInvoiceMapper {

    private final UniDigitalInvoiceCalculator calculator;
    private final ExchangeRateRepository exchangeRateRepository;
    private final CommercialOfficeResolverService commercialOfficeResolverService;

    public UniDigitalInvoiceMapper(
            UniDigitalInvoiceCalculator calculator,
            ExchangeRateRepository exchangeRateRepository,
            CommercialOfficeResolverService commercialOfficeResolverService
    ) {
        this.calculator = calculator;
        this.exchangeRateRepository = exchangeRateRepository;
        this.commercialOfficeResolverService = commercialOfficeResolverService;
    }

    public UniDigitalInvoiceRequest toRequest(
            Sale sale,
            String seriesStrongId
    ) {
        validateSale(sale);

        ExchangeRate exchangeRateEntity = exchangeRateRepository
                .findTopByCurrencyCodeOrderByCreatedAtDesc(CurrencyCode.USD)
                .orElseThrow(() -> new IllegalArgumentException("EXCHANGE_RATE_NOT_FOUND"));

        BigDecimal exchangeRate = exchangeRateEntity.getRate();
        validateExchangeRate(exchangeRate);

        Customer customer = sale.getCustomer();
        List<SaleItem> items = sale.getItems();

        BigDecimal subtotal = calculator.calculateSubtotal(items);
        BigDecimal exemptAmount = calculator.calculateExemptAmount(items);
        BigDecimal taxBase = calculator.calculateTaxBase(items);
        BigDecimal discount = BigDecimal.ZERO;
        BigDecimal subtotalPlusDiscount = calculator.calculateSubtotalPlusDiscount(subtotal, discount);
        BigDecimal taxAmount = calculator.calculateTaxAmount(items);
        BigDecimal taxes = taxAmount;
        BigDecimal taxPercent = calculator.calculateTaxPercent(items);
        BigDecimal total = calculator.calculateTotal(subtotalPlusDiscount, taxes);
        BigDecimal grandTotal = calculator.calculateGrandTotal(total);

        validateSaleTotals(sale, taxAmount, total);

        BigDecimal subtotalVES = calculator.calculateSubtotalVES(subtotal, exchangeRate);
        BigDecimal exemptAmountVES = calculator.calculateSubtotalVES(exemptAmount, exchangeRate);
        BigDecimal taxBaseVES = calculator.calculateTaxBaseVES(taxBase, exchangeRate);
        BigDecimal discountVES = calculator.calculateDiscountVES(discount, exchangeRate);
        BigDecimal subtotalPlusDiscountVES = calculator.calculateSubtotalPlusDiscountVES(subtotalPlusDiscount, exchangeRate);
        BigDecimal taxAmountVES = calculator.calculateTaxAmountVES(taxAmount, exchangeRate);
        BigDecimal taxesVES = calculator.calculateTaxesVES(taxes, exchangeRate);
        BigDecimal totalVES = calculator.calculateTotalVES(total, exchangeRate);
        //BigDecimal grandTotalVES = calculator.calculateGrandTotalVES(grandTotal, exchangeRate);


        String sucursalStrongId = commercialOfficeResolverService.getDefaultStrongId();

        UniDigitalInvoiceRequest request = new UniDigitalInvoiceRequest();

        BigDecimal igtfBaseAmount =
                calculator.calculateIgtfBaseAmount(total);

        BigDecimal igtfAmount =
                calculator.calculateIgtfAmount(igtfBaseAmount);

        BigDecimal igtfBaseAmountVES =
                calculator.calculateIgtfBaseAmountVES(
                        igtfBaseAmount,
                        exchangeRate
                );

        BigDecimal igtfAmountVES = calculator.calculateIgtfAmountVES(
                igtfAmount,
                exchangeRate
        );

        BigDecimal grandTotalVES =
                totalVES
                        .add(igtfAmountVES)
                        .setScale(6, RoundingMode.HALF_UP);


        request.setIgtfBaseAmount(igtfBaseAmount);
        request.setIgtfAmount(igtfAmount);

        request.setIgtfBaseAmountVES(igtfBaseAmountVES);
        request.setIgtfAmountVES(igtfAmountVES);

        request.setSerieStrongId(seriesStrongId);
        request.setSucursalStrongId(sucursalStrongId);
        request.setTemplateName("SandboxBS-USD");
        request.setDocumentType(UniDigitalDocumentType.FA.getCode());
        request.setNumber(resolveDocumentNumber(sale));
        request.setEmissionDateAndTime(
                Instant.now().truncatedTo(ChronoUnit.MILLIS).toString()
        );
        request.setPaymentType(resolvePaymentType(sale));

        request.setName(requireText(customer.getName(), "CUSTOMER_NAME_REQUIRED"));
        request.setFiscalRegistryCode(extractCode(customer.getIdentificationNumber()));
        request.setFiscalRegistry(extractNumber(customer.getIdentificationNumber()));
        request.setAddress(requireText(customer.getAddress(), "CUSTOMER_ADDRESS_REQUIRED"));
        request.setPhone(requireText(customer.getPhone(), "CUSTOMER_PHONE_REQUIRED"));
        request.setEmailTo(requireText(customer.getEmail(), "CUSTOMER_EMAIL_REQUIRED"));

        request.setCurrency("USD");

        request.setExemptAmount(exemptAmount);
        request.setTaxBase(taxBase);
        request.setSubtotal(subtotal);
        request.setDiscount(discount);
        request.setSubtotalPlusDiscount(subtotalPlusDiscount);
        request.setTaxAmount(taxAmount);
        request.setTaxPercent(taxPercent);
        request.setTaxes(taxes);
        request.setTotal(total);
        //request.setGrandTotal(grandTotal);
        //grandTotal = total.add(igtfAmount);
        grandTotal =
                total
                        .add(igtfAmount)
                        .setScale(6, RoundingMode.HALF_UP);

        request.setGrandTotal(
                grandTotal.setScale(6, RoundingMode.HALF_UP)
        );

        request.setTaxPercentReduced(calculator.getReducedTaxPercent());
        request.setTaxPercentSumptuary(calculator.getSumptuaryTaxPercent());
        request.setIgtfPercentage(calculator.getIgtfPercentage());

        request.setConversionCurrency("VES");
        request.setExemptAmountVES(exemptAmountVES);
        request.setTaxBaseVES(taxBaseVES);
        request.setSubtotalVES(subtotalVES);
        request.setDiscountVES(discountVES);
        request.setSubtotalPlusDiscountVES(subtotalPlusDiscountVES);
        request.setTaxAmountVES(taxAmountVES);
        request.setTaxesVES(taxesVES);
        request.setTotalVES(totalVES);

        request.setGrandTotalVES(grandTotalVES);

        request.setExchangeRate(exchangeRate);

        request.setDetails(
                items.stream()
                        .map(this::mapDetail)
                        .toList()
        );

        return request;
    }

    private UniDigitalInvoiceDetailRequest mapDetail(SaleItem item) {
        validateItem(item);

        String taxCode = item.getVariant().getTaxCode();

        BigDecimal amount = calculator.calculateItemAmount(item);
        BigDecimal taxAmount = calculator.calculateItemTaxAmount(item);
        BigDecimal totalAmount = calculator.calculateItemTotalAmount(item);

        UniDigitalInvoiceDetailRequest detail = new UniDigitalInvoiceDetailRequest();
        detail.setDescription(resolveDescription(item));
        detail.setQuantity(item.getQuantity());
        detail.setUnitPrice(item.getUnitPrice());
        detail.setAmount(amount);
        detail.setTaxAmount(taxAmount);
        detail.setTaxPercent(calculator.getTaxPercentFromCode(taxCode));
        detail.setTaxCode(taxCode);
        detail.setIsExempt(calculator.isExempt(item));
        detail.setOperationCode("C001");
        detail.setAmountPlusDiscount(amount);
        detail.setTotalAmount(totalAmount);
        detail.setProductType(1);

        return detail;
    }

    private void validateSale(Sale sale) {
        if (sale == null) {
            throw new IllegalArgumentException("SALE_REQUIRED");
        }
        if (sale.getCustomer() == null) {
            throw new IllegalArgumentException("SALE_CUSTOMER_REQUIRED");
        }
        if (sale.getItems() == null || sale.getItems().isEmpty()) {
            throw new IllegalArgumentException("SALE_ITEMS_REQUIRED");
        }
        if (sale.getSalePaymentType() == null) {
            throw new IllegalArgumentException("SALE_PAYMENT_TYPE_REQUIRED");
        }
        if (sale.getDate() == null) {
            throw new IllegalArgumentException("SALE_DATE_REQUIRED");
        }
    }

    private void validateExchangeRate(BigDecimal exchangeRate) {
        if (exchangeRate == null || exchangeRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("EXCHANGE_RATE_REQUIRED");
        }
    }

    private void validateSaleTotals(Sale sale, BigDecimal taxAmount, BigDecimal total) {
        if (sale.getTotalTax() != null && sale.getTotalTax().compareTo(taxAmount) != 0) {
            throw new IllegalArgumentException("SALE_TOTAL_TAX_MISMATCH");
        }
        if (sale.getTotalAmount() != null && sale.getTotalAmount().compareTo(total) != 0) {
            throw new IllegalArgumentException("SALE_TOTAL_AMOUNT_MISMATCH");
        }
    }

    private void validateItem(SaleItem item) {
        if (item == null) {
            throw new IllegalArgumentException("SALE_ITEM_REQUIRED");
        }
        if (item.getProduct() == null) {
            throw new IllegalArgumentException("SALE_ITEM_PRODUCT_REQUIRED");
        }
        if (item.getVariant() == null) {
            throw new IllegalArgumentException("SALE_ITEM_VARIANT_REQUIRED");
        }
        if (item.getQuantity() == null) {
            throw new IllegalArgumentException("SALE_ITEM_QUANTITY_REQUIRED");
        }
        if (item.getUnitPrice() == null) {
            throw new IllegalArgumentException("SALE_ITEM_UNIT_PRICE_REQUIRED");
        }
        if (item.getVariant().getTaxCode() == null || item.getVariant().getTaxCode().isBlank()) {
            throw new IllegalArgumentException("SALE_ITEM_TAX_CODE_REQUIRED");
        }
    }

    private String resolveDescription(SaleItem item) {
        if (item.getProduct().getDescription() != null && !item.getProduct().getDescription().isBlank()) {
            return item.getProduct().getDescription();
        }
        if (item.getProduct().getName() != null && !item.getProduct().getName().isBlank()) {
            return item.getProduct().getName();
        }
        return "ITEM";
    }

    private Integer resolveDocumentNumber(Sale sale) {
        String invoiceNumber = sale.getInvoiceNumber();

        if (invoiceNumber != null) {
            String digits = invoiceNumber.replaceAll("\\D+", "");
            if (!digits.isBlank()) {
                try {
                    return Integer.valueOf(digits);
                } catch (NumberFormatException ignored) {
                }
            }
        }

        if (sale.getId() != null) {
            return Math.toIntExact(sale.getId());
        }

        throw new IllegalArgumentException("DOCUMENT_NUMBER_REQUIRED");
    }

    private String resolvePaymentType(Sale sale) {
        return sale.getSalePaymentType().name();
    }

    private String extractCode(String identificationNumber) {
        if (identificationNumber == null || identificationNumber.isBlank()) {
            return "V";
        }

        String value = identificationNumber.trim();
        char first = Character.toUpperCase(value.charAt(0));

        if (Character.isLetter(first)) {
            return String.valueOf(first);
        }

        return "V";
    }

    private String extractNumber(String identificationNumber) {
        if (identificationNumber == null || identificationNumber.isBlank()) {
            throw new IllegalArgumentException("CUSTOMER_IDENTIFICATION_REQUIRED");
        }

        String value = identificationNumber.trim();

        if (Character.isLetter(value.charAt(0))) {
            value = value.substring(1);
        }

        String digits = value.replaceAll("\\D+", "");
        if (digits.isBlank()) {
            throw new IllegalArgumentException("CUSTOMER_IDENTIFICATION_NUMBER_REQUIRED");
        }

        return digits;
    }

    private String requireText(String value, String error) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(error);
        }
        return value;
    }
}*/