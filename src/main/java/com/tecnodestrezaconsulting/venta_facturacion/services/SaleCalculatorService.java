

package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.SalePreviewItemDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SalePreviewRequestDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SalePreviewResponseDTO;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.services.ExchangeRateService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/*@Service
public class SaleCalculatorService {

    private final ExchangeRateService exchangeRateService;

    // 🔥 BASE FIJA DEL SISTEMA (ERP CORRECTO)
    private static final CurrencyCode BASE_CURRENCY = CurrencyCode.USD;

    public SaleCalculatorService(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    public SalePreviewResponseDTO calculatePreview(SalePreviewRequestDTO request) {

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal discountTotal = BigDecimal.ZERO;

        for (SalePreviewItemDTO item : request.getItems()) {

            BigDecimal qty = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
            BigDecimal price = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;

            BigDecimal lineTotal = price.multiply(qty);

            BigDecimal discount = item.getDiscount() != null
                    ? item.getDiscount()
                    : BigDecimal.ZERO;

            subtotal = subtotal.add(lineTotal);
            discountTotal = discountTotal.add(discount);
        }

        BigDecimal net = subtotal.subtract(discountTotal);
        BigDecimal tax = net.multiply(new BigDecimal("0.16"));
        BigDecimal total = net.add(tax);

        // ===============================
        // DISPLAY CURRENCY (solo UI)
        // ===============================
        String displayCurrency = request.getCurrency() != null
                ? request.getCurrency()
                : "USD";

        // ===============================
        // EXCHANGE RATE (SIEMPRE BASE USD → VES)
        // ===============================
        BigDecimal exchangeRate =
                exchangeRateService.getLatestRate(BASE_CURRENCY);

        // ===============================
        // RESPONSE (BASE SIEMPRE USD)
        // ===============================
        SalePreviewResponseDTO response = new SalePreviewResponseDTO();

        response.setSubtotal(subtotal);
        response.setDiscountTotal(discountTotal);
        response.setNet(net);
        response.setTax(tax);
        response.setTotal(total);

        response.setCurrency(displayCurrency);
        response.setExchangeRate(exchangeRate);

        return response;
    }
}*/

@Service
public class SaleCalculatorService {

    private final ExchangeRateService exchangeRateService;

    private static final CurrencyCode BASE_CURRENCY = CurrencyCode.USD;
    private static final BigDecimal TAX_RATE = new BigDecimal("0.16");

    public SaleCalculatorService(ExchangeRateService exchangeRateService) {
        this.exchangeRateService = exchangeRateService;
    }

    public SalePreviewResponseDTO calculatePreview(SalePreviewRequestDTO request) {

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal discountTotal = BigDecimal.ZERO;

        for (SalePreviewItemDTO item : request.getItems()) {

            BigDecimal qty = item.getQuantity() != null ? item.getQuantity() : BigDecimal.ZERO;
            BigDecimal price = item.getUnitPrice() != null ? item.getUnitPrice() : BigDecimal.ZERO;

            BigDecimal lineTotal = price.multiply(qty);

            subtotal = subtotal.add(lineTotal);

            // ===============================
            // FIX: discount como porcentaje seguro
            // ===============================
            BigDecimal discountPercent =
                    item.getDiscount() != null ? item.getDiscount() : BigDecimal.ZERO;

            BigDecimal discountAmount = lineTotal
                    .multiply(discountPercent)
                    .divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP);

            discountTotal = discountTotal.add(discountAmount);
        }

        BigDecimal net = subtotal.subtract(discountTotal);
        BigDecimal tax = net.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = net.add(tax).setScale(2, RoundingMode.HALF_UP);

        // ===============================
        // CURRENCY DISPLAY ONLY
        // ===============================
        String displayCurrency = request.getCurrency() != null
                ? request.getCurrency()
                : "USD";

        // ===============================
        // EXCHANGE RATE (BASE USD → VES)
        // ===============================
        BigDecimal exchangeRate =
                exchangeRateService.getLatestRate(BASE_CURRENCY);

        if (exchangeRate == null || exchangeRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("INVALID_EXCHANGE_RATE");
        }

        // ===============================
        // RESPONSE (BASE USD)
        // ===============================
        SalePreviewResponseDTO response = new SalePreviewResponseDTO();

        response.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        response.setDiscountTotal(discountTotal.setScale(2, RoundingMode.HALF_UP));
        response.setNet(net);
        response.setTax(tax);
        response.setTotal(total);

        response.setCurrency(displayCurrency);
        response.setExchangeRate(exchangeRate);

        return response;
    }
}