package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.factory;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.services.CommercialOfficeResolverService;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.builder.BaseInvoiceData;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.calculator.UniDigitalInvoiceCalculator;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.UniDigitalDocumentType;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.models.ExchangeRate;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.repositories.ExchangeRateRepository;
import com.tecnodestrezaconsulting.venta_facturacion.models.Customer;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.service.UniDigitalSeriesService;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class BaseInvoiceFactory {

    private final ExchangeRateRepository exchangeRateRepository;

    private final CommercialOfficeResolverService commercialOfficeResolverService;

    private final UniDigitalInvoiceCalculator calculator;
    private final UniDigitalSeriesService  uniDigitalSeriesService;

    public BaseInvoiceData create(
            Sale sale,
            InvoiceRequestContext context
    ) {

        validateSale(sale);

        ExchangeRate exchangeRateEntity =
                exchangeRateRepository
                        .findTopByCurrencyCodeOrderByCreatedAtDesc(
                                CurrencyCode.USD
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "EXCHANGE_RATE_NOT_FOUND"
                                )
                        );

        BigDecimal exchangeRate =
                exchangeRateEntity.getRate();

        UniDigitalInvoiceRequest request =
                new UniDigitalInvoiceRequest();

        Customer customer = sale.getCustomer();

        request.setSerieStrongId(
                uniDigitalSeriesService.getActiveStrongId()
        );

        request.setSucursalStrongId(
                commercialOfficeResolverService.getDefaultStrongId()
        );

        request.setTemplateName("SandboxBS-USD");

        request.setDocumentType(
                UniDigitalDocumentType.FA.getCode()
        );

        request.setNumber(resolveDocumentNumber(sale));

        request.setEmissionDateAndTime(
                Instant.now()
                        .truncatedTo(ChronoUnit.MILLIS)
                        .toString()
        );

        request.setPaymentType(
                sale.getSalePaymentType().name()
        );

        request.setName(customer.getName());

        request.setFiscalRegistryCode(
                extractCode(customer.getIdentificationNumber())
        );

        request.setFiscalRegistry(
                extractNumber(customer.getIdentificationNumber())
        );

        request.setAddress(customer.getAddress());

        request.setPhone(customer.getPhone());

        request.setEmailTo(customer.getEmail());

        request.setCurrency("USD");

        request.setConversionCurrency("VES");

        request.setExchangeRate(exchangeRate);

        request.setTaxPercentReduced(
                calculator.getReducedTaxPercent()
        );

        request.setTaxPercentSumptuary(
                calculator.getSumptuaryTaxPercent()
        );


        request.setIgtfPercentage(
                calculator.getIgtfPercentage().multiply(new BigDecimal("100"))
        );

        request.setTaxPercent(calculator.getGeneralTaxPercent());

        return BaseInvoiceData.builder()
                .request(request)
                .exchangeRate(exchangeRate)
                .customer(customer)
                .items(sale.getItems())
                .build();
    }

    private void validateSale(Sale sale) {

        if (sale == null) {
            throw new IllegalArgumentException(
                    "SALE_REQUIRED"
            );
        }

        if (sale.getCustomer() == null) {
            throw new IllegalArgumentException(
                    "SALE_CUSTOMER_REQUIRED"
            );
        }

        if (sale.getItems() == null
                || sale.getItems().isEmpty()) {

            throw new IllegalArgumentException(
                    "SALE_ITEMS_REQUIRED"
            );
        }

        if (sale.getSalePaymentType() == null) {
            throw new IllegalArgumentException(
                    "SALE_PAYMENT_TYPE_REQUIRED"
            );
        }

        if (sale.getDate() == null) {
            throw new IllegalArgumentException(
                    "SALE_DATE_REQUIRED"
            );
        }
    }

    private Integer resolveDocumentNumber(Sale sale) {

        String invoiceNumber =
                sale.getInvoiceNumber();

        if (invoiceNumber != null) {

            String digits =
                    invoiceNumber.replaceAll("\\D+", "");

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

        throw new IllegalArgumentException(
                "DOCUMENT_NUMBER_REQUIRED"
        );
    }

    private String extractCode(
            String identificationNumber
    ) {

        if (identificationNumber == null
                || identificationNumber.isBlank()) {

            return "V";
        }

        String value =
                identificationNumber.trim();

        char first =
                Character.toUpperCase(
                        value.charAt(0)
                );

        if (Character.isLetter(first)) {
            return String.valueOf(first);
        }

        return "V";
    }

    private String extractNumber(
            String identificationNumber
    ) {

        if (identificationNumber == null
                || identificationNumber.isBlank()) {

            throw new IllegalArgumentException(
                    "CUSTOMER_IDENTIFICATION_REQUIRED"
            );
        }

        String value =
                identificationNumber.trim();

        if (Character.isLetter(value.charAt(0))) {
            value = value.substring(1);
        }

        String digits =
                value.replaceAll("\\D+", "");

        if (digits.isBlank()) {

            throw new IllegalArgumentException(
                    "CUSTOMER_IDENTIFICATION_NUMBER_REQUIRED"
            );
        }

        return digits;
    }
}
