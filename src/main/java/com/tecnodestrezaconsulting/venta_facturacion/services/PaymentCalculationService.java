package com.tecnodestrezaconsulting.venta_facturacion.services;
import com.tecnodestrezaconsulting.venta_facturacion.dto.*;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.models.ExchangeRate;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.repositories.ExchangeRateRepository;
import com.tecnodestrezaconsulting.venta_facturacion.models.CompanySettings;
import com.tecnodestrezaconsulting.venta_facturacion.models.PaymentMethod;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.CompanySettingsRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PaymentCalculationService {

    private static final BigDecimal IGTF_RATE = new BigDecimal("0.03");
    private static final int SCALE = 2;

    private final CompanySettingsRepository companyRepository;
    private final ExchangeRateRepository exchangeRateRepository;

    public PaymentCalculationService(
            CompanySettingsRepository companyRepository,
            ExchangeRateRepository exchangeRateRepository
    ) {
        this.companyRepository = companyRepository;
        this.exchangeRateRepository = exchangeRateRepository;
    }

    public PaymentSimulationResponseDTO calculate(PaymentSimulationRequestDTO request) {

        ExchangeRate rate = exchangeRateRepository
                .findTopByCurrencyCodeOrderByCreatedAtDesc(CurrencyCode.USD)
                .orElseThrow(() -> new IllegalArgumentException("USD_EXCHANGE_RATE_NOT_FOUND"));

        BigDecimal usdRate = rate.getRate();

        if (usdRate == null || usdRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("INVALID_EXCHANGE_RATE");
        }

        CompanySettings company = companyRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException("COMPANY_NOT_CONFIGURED"));

        BigDecimal paidTotal = BigDecimal.ZERO;
        BigDecimal igtfBase = BigDecimal.ZERO;

        if (request.getTransactions() != null) {

            for (PaymentTransactionDTO t : request.getTransactions()) {

                BigDecimal amount = t.getAmountPaid() != null
                        ? t.getAmountPaid()
                        : BigDecimal.ZERO;

                amount = amount.setScale(SCALE, RoundingMode.HALF_UP);

                boolean isUsd = "USD".equalsIgnoreCase(t.getCurrency());

                boolean isCash = PaymentMethod.CASH.name()
                        .equalsIgnoreCase(String.valueOf(t.getPaymentMethod()));

                BigDecimal amountUsd;
                BigDecimal amountVes;

                if (isUsd) {
                    amountUsd = amount;
                    amountVes = amount.multiply(usdRate).setScale(SCALE, RoundingMode.HALF_UP);
                } else {
                    amountVes = amount;
                    amountUsd = amount.divide(usdRate, SCALE, RoundingMode.HALF_UP);
                }

                // =====================================================
                // DTO NORMALIZADO
                // =====================================================

                t.setAmountUsd(amountUsd);

                t.setAmountVes(amountVes);

                t.setIsForeignCurrencyCash(
                        isCash && isUsd
                );

                // =====================================================
                // TOTAL PAGADO
                // =====================================================

                paidTotal = paidTotal
                        .add(amountUsd)
                        .setScale(SCALE, RoundingMode.HALF_UP);

                // =====================================================
                // BASE IGTF
                // SOLO EFECTIVO USD
                // =====================================================

                if (Boolean.TRUE.equals(company.getIgtfEnabled())
                        && Boolean.TRUE.equals(company.getSpecialTaxpayer())
                        && isCash
                        && isUsd) {

                    igtfBase = igtfBase
                            .add(amountUsd)
                            .setScale(SCALE, RoundingMode.HALF_UP);
                }
            }
        }

        // =====================================================
        // IGTF
        // =====================================================

        BigDecimal igtfAmount = igtfBase
                .multiply(IGTF_RATE)
                .setScale(SCALE, RoundingMode.HALF_UP);

        // =====================================================
        // TOTAL FINAL
        // =====================================================

        BigDecimal saleBaseTotal = request.getTotal()
                .setScale(SCALE, RoundingMode.HALF_UP);

        BigDecimal finalTotal = saleBaseTotal
                .add(igtfAmount)
                .setScale(SCALE, RoundingMode.HALF_UP);

        // =====================================================
        // RESTANTE
        // =====================================================

        BigDecimal remaining = finalTotal
                .subtract(paidTotal)
                .setScale(SCALE, RoundingMode.HALF_UP);

        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remaining = BigDecimal.ZERO;
        }

        boolean fullyPaid = remaining.compareTo(BigDecimal.ZERO) <= 0;

        // =====================================================
        // IGTF DTO
        // =====================================================

        IgtfCalculationDTO igtf = new IgtfCalculationDTO();
        igtf.setBase(igtfBase);
        igtf.setRate(IGTF_RATE);
        igtf.setAmount(igtfAmount);

        // =====================================================
        // RESPONSE
        // =====================================================

        PaymentSimulationResponseDTO response =
                new PaymentSimulationResponseDTO();

        response.setSaleTotal(finalTotal);

        response.setPaid(
                paidTotal.setScale(SCALE, RoundingMode.HALF_UP)
        );

        response.setRemaining(
                remaining.setScale(SCALE, RoundingMode.HALF_UP)
        );

        response.setFullyPaid(fullyPaid);
        response.setValid(fullyPaid);

        response.setIgtf(igtf);

        response.setTransactions(request.getTransactions());

        return response;
    }
}

