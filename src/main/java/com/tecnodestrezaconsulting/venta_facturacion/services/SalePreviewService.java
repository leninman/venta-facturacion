package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.*;
import com.tecnodestrezaconsulting.venta_facturacion.models.CompanySettings;
import com.tecnodestrezaconsulting.venta_facturacion.models.PaymentMethod;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.CompanySettingsRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class SalePreviewService {

    private final CompanySettingsRepository companyRepository;

    private static final BigDecimal IVA_RATE = new BigDecimal("0.16");
    private static final BigDecimal IGTF_RATE = new BigDecimal("0.03");

    public SalePreviewService(CompanySettingsRepository companyRepository) {
        this.companyRepository = companyRepository;
    }

    public SaleFullPreviewResponseDTO preview(SaleFullPreviewRequestDTO request) {

        CompanySettings company = companyRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException("COMPANY_NOT_CONFIGURED"));

        // =========================
        // 1. ITEMS CALCULATION
        // =========================
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal discountTotal = BigDecimal.ZERO;

        for (SaleItemDTO item : request.getItems()) {

            BigDecimal unitPrice = item.getUnitPrice() != null
                    ? item.getUnitPrice()
                    : BigDecimal.ZERO;

            BigDecimal qty = item.getQuantity() != null
                    ? item.getQuantity()
                    : BigDecimal.valueOf(0);

            BigDecimal base = unitPrice.multiply(qty);

            BigDecimal discount = item.getDiscount() != null
                    ? item.getDiscount()
                    : BigDecimal.ZERO;

            subtotal = subtotal.add(base);
            discountTotal = discountTotal.add(discount);
        }

        BigDecimal net = subtotal.subtract(discountTotal);
        BigDecimal tax = net.multiply(IVA_RATE);

        // =========================
        // 2. PAYMENTS + IGTF
        // =========================
        BigDecimal paid = BigDecimal.ZERO;
        BigDecimal igtfBase = BigDecimal.ZERO;

        for (PaymentTransactionDTO t : request.getTransactions()) {

            BigDecimal amount = t.getAmountPaid() != null
                    ? t.getAmountPaid()
                    : BigDecimal.ZERO;

            paid = paid.add(amount);

            boolean isCash = PaymentMethod.CASH.name().equalsIgnoreCase(String.valueOf(t.getPaymentMethod()));

            boolean isForeign =
                    CurrencyCode.USD.name().equalsIgnoreCase(t.getCurrency())
                            || CurrencyCode.EUR.name().equalsIgnoreCase(t.getCurrency());

            boolean applyIgtf =
                    Boolean.TRUE.equals(company.getIgtfEnabled())
                            && Boolean.TRUE.equals(company.getSpecialTaxpayer())
                            && isCash
                            && isForeign;

            if (applyIgtf) {
                igtfBase = igtfBase.add(amount);
            }
        }

        BigDecimal igtf = igtfBase.multiply(IGTF_RATE);

        BigDecimal total = net.add(tax).add(igtf);
        BigDecimal remaining = total.subtract(paid);

        // =========================
        // 3. RESPONSE
        // =========================
        SaleFullPreviewResponseDTO response = new SaleFullPreviewResponseDTO();

        response.setSubtotal(subtotal);
        response.setDiscountTotal(discountTotal);
        response.setNet(net);

        response.setTax(tax);
        response.setIgtf(igtf);

        response.setTotal(total);

        response.setPaid(paid);
        response.setRemaining(remaining);

        response.setFullyPaid(remaining.compareTo(BigDecimal.ZERO) <= 0);
        response.setValid(remaining.compareTo(BigDecimal.ZERO) <= 0);

        return response;
    }



}