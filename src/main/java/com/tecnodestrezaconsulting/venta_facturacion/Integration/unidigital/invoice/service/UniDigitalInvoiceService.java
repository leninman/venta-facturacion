package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalSession;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.service.UniDigitalAuthService;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.client.UniDigitalClient;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.context.InvoiceRequestContext;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.request.UniDigitalInvoiceRequest;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.response.UniDigitalInvoiceResponse;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.enums.InvoiceMode;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.orchestrator.UniDigitalInvoiceOrchestrator;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UniDigitalInvoiceService {

    private final UniDigitalClient client;
    private final UniDigitalAuthService authService;
    private final UniDigitalInvoiceOrchestrator uniDigitalInvoiceOrchestrator;
    private final ObjectMapper objectMapper;

    @Value("${app.unidigital.enabled:true}")
    private boolean uniDigitalEnabled;

    public UniDigitalInvoiceResponse createAndApproveInvoice(
            Sale sale,
            InvoiceRequestContext context
    ) {

        if (!uniDigitalEnabled) {
            log.info("UniDigital disabled - skipping invoice for sale {}", sale.getId());
            return null;
        }

        UniDigitalSession session = authService.getSession();

        String strongId = session.getSeries()
                .stream()
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("NO_ACTIVE_SERIES_IN_UNIDIGITAL_SESSION"))
                .getStrongId();

        /*InvoiceRequestContext context =
                InvoiceRequestContext.builder()
                        .mode(InvoiceMode.ITEM_DISCOUNT)
                        .currencyCode(CurrencyCode.USD)
                        .applyIgtf(true)
                        .igtfBaseAmount(new BigDecimal("10.00"))
                        .globalDiscount(BigDecimal.ZERO)
                        .itemDiscountsByIndex(Map.of(
                                0, new BigDecimal("2.00"),
                                1, new BigDecimal("3.00")
                        ))
                        .build();*/

        UniDigitalInvoiceRequest request =
                uniDigitalInvoiceOrchestrator.buildInvoice(sale, context);

        request.setSerieStrongId(strongId);

        logRequest(request);
        validateRequest(request);

        UniDigitalInvoiceResponse response =
                client.post(
                        "/documents/createandapprove",
                        request,
                        UniDigitalInvoiceResponse.class
                );

        log.info("UniDigital invoice created for sale {}", sale.getId());
        return response;
    }

    private void logRequest(UniDigitalInvoiceRequest request) {
        try {
            String json = objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(request);

            log.info("\n🔥 ===== UNIDIGITAL REQUEST =====\n{}\n", json);

        } catch (Exception e) {
            log.error("Error serializing UniDigital request", e);
        }
    }

    private void validateRequest(UniDigitalInvoiceRequest request) {

        if (request == null) throw new IllegalArgumentException("REQUEST_NULL");
        if (request.getSerieStrongId() == null) throw new IllegalArgumentException("SERIE_REQUIRED");
        if (request.getDetails() == null || request.getDetails().isEmpty()) throw new IllegalArgumentException("DETAILS_REQUIRED");
        if (request.getTotal() == null || request.getTotal().compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("TOTAL_INVALID");
        if (request.getTaxAmount() == null) throw new IllegalArgumentException("TAX_AMOUNT_REQUIRED");
        if (request.getExchangeRate() == null || request.getExchangeRate().compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("EXCHANGE_RATE_INVALID");

        if (request.getTaxPercentReduced() == null) throw new IllegalArgumentException("TAX_PERCENT_REDUCED_MISSING");
        if (request.getTaxPercentSumptuary() == null) throw new IllegalArgumentException("TAX_PERCENT_SUMPTUARY_MISSING");
        if (request.getIgtfPercentage() == null) throw new IllegalArgumentException("IGTF_PERCENTAGE_MISSING");

        if (request.getCurrency() == null || request.getConversionCurrency() == null)
            throw new IllegalArgumentException("CURRENCY_CONFIGURATION_MISSING");

        request.getDetails().forEach(detail -> {

            if (detail.getQuantity() == null || detail.getQuantity().compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalArgumentException("INVALID_DETAIL_QUANTITY");

            if (detail.getUnitPrice() == null)
                throw new IllegalArgumentException("INVALID_DETAIL_UNIT_PRICE");

            if (detail.getTaxCode() == null || detail.getTaxCode().isBlank())
                throw new IllegalArgumentException("INVALID_TAX_CODE");

            if (detail.getTotalAmount() == null)
                throw new IllegalArgumentException("INVALID_DETAIL_TOTAL");
        });
    }
}