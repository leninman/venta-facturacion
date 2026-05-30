package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SaleTransactionDTO;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.models.ExchangeRate;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.repositories.ExchangeRateRepository;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.CompanySettingsRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.SaleTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SaleTransactionService {

    private final ExchangeRateRepository exchangeRateRepository;
    private final SaleTransactionRepository saleTransactionRepository;
    private final CompanySettingsRepository companyRepository;

    private static final String BASE_CURRENCY = "VES";

    private static final BigDecimal DEFAULT_IGTF =
            new BigDecimal("0.03");

    /*@Transactional
    public TransactionSummary saveSaleTransactions(Sale sale, SaleDTO saleDTO) {

        if (saleDTO == null ||
                saleDTO.getTransactions() == null ||
                saleDTO.getTransactions().isEmpty()) {
            return new TransactionSummary(false, BigDecimal.ZERO, BigDecimal.ZERO, Map.of());
        }

        CompanySettings company = companyRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException("COMPANY_NOT_CONFIGURED"));

        BigDecimal igtfRate = company.getIgtfPercentage() != null
                ? company.getIgtfPercentage()
                : DEFAULT_IGTF;

        boolean hasUsdTransaction = false;

        // ✔ BASE IGTF (lo importante)
        BigDecimal igtfBaseTotal = BigDecimal.ZERO;

        // ✔ IGTF MONTO
        BigDecimal igtfTotal = BigDecimal.ZERO;

        Map<Integer, BigDecimal> igtfByIndex = new HashMap<>();

        for (int i = 0; i < saleDTO.getTransactions().size(); i++) {

            SaleTransactionDTO dto = saleDTO.getTransactions().get(i);

            // =========================
            // VALIDATIONS
            // =========================
            if (dto.getTransactionType() == null)
                throw new IllegalArgumentException("TRANSACTION_TYPE_REQUIRED");

            if (dto.getPaymentMethod() == null)
                throw new IllegalArgumentException("PAYMENT_METHOD_REQUIRED");

            if (dto.getCurrency() == null)
                throw new IllegalArgumentException("CURRENCY_REQUIRED");

            if (dto.getAmountPaid() == null ||
                    dto.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0)
                throw new IllegalArgumentException("INVALID_AMOUNT_PAID");

            BigDecimal baseAmount = dto.getAmountPaid();
            BigDecimal igtfAmount = BigDecimal.ZERO;

            SaleTransaction tx = new SaleTransaction();
            tx.setSale(sale);
            tx.setTransactionType(dto.getTransactionType());
            tx.setPaymentMethod(dto.getPaymentMethod());
            tx.setCurrency(dto.getCurrency());
            tx.setAmountPaid(baseAmount);
            tx.setReference(dto.getReference());
            tx.setNote(dto.getNote());
            tx.setCreatedAt(LocalDateTime.now());

            // =========================
            // CURRENCY
            // =========================
            if (dto.getCurrency() == CurrencyCode.USD) {

                tx.setExchangeRate(BigDecimal.ONE);
                tx.setExchangeRateUsed(BigDecimal.ONE);
                tx.setExchangeRateDate(LocalDate.now());
                tx.setExchangeRateSource("SYSTEM");

                tx.setAmountInBaseCurrency(baseAmount);

                hasUsdTransaction = true;
            }

            else if (BASE_CURRENCY.equals(dto.getCurrency().name())) {

                ExchangeRate rate = exchangeRateRepository
                        .findTopByCurrencyCodeOrderByCreatedAtDesc(CurrencyCode.USD)
                        .orElseThrow(() -> new IllegalArgumentException("USD_EXCHANGE_RATE_NOT_FOUND"));

                BigDecimal exchangeRate = rate.getRate();

                BigDecimal amountInUsd = baseAmount
                        .divide(exchangeRate, 8, RoundingMode.HALF_UP)
                        .setScale(2, RoundingMode.HALF_UP);

                tx.setExchangeRate(exchangeRate);
                tx.setExchangeRateUsed(exchangeRate);
                tx.setExchangeRateDate(rate.getRateDate());
                tx.setExchangeRateSource(rate.getSource());
                tx.setAmountInBaseCurrency(amountInUsd);
            }

            else {
                throw new IllegalArgumentException("UNSUPPORTED_CURRENCY");
            }

            // =========================
            // IGTF LOGIC (FIXED)
            // =========================

            boolean isForeignCurrency =
                    dto.getCurrency() == CurrencyCode.USD
                            || dto.getCurrency() == CurrencyCode.EUR;

            boolean applyIgtf =
                    Boolean.TRUE.equals(company.getIgtfEnabled())
                            && Boolean.TRUE.equals(company.getSpecialTaxpayer())
                            && dto.getPaymentMethod() == PaymentMethod.CASH
                            && isForeignCurrency;

            if (applyIgtf) {

                igtfBaseTotal = igtfBaseTotal.add(baseAmount);

                igtfAmount = baseAmount
                        .multiply(igtfRate)
                        .setScale(2, RoundingMode.HALF_UP);

                igtfTotal = igtfTotal.add(igtfAmount);
            }

            BigDecimal netAmount = baseAmount.add(igtfAmount);

            tx.setIgtfApplied(applyIgtf);
            tx.setIgtfAmount(igtfAmount);
            tx.setNetAmount(netAmount);

            saleTransactionRepository.save(tx);

            igtfByIndex.put(i, igtfAmount);
        }

        return new TransactionSummary(
                hasUsdTransaction,
                igtfBaseTotal,
                igtfTotal,
                igtfByIndex
        );
    }*/

    @Transactional
    public TransactionSummary saveSaleTransactions(Sale sale, SaleDTO saleDTO) {

        CompanySettings company = companyRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException("COMPANY_NOT_CONFIGURED"));

        BigDecimal rate = company.getIgtfPercentage() != null
                ? company.getIgtfPercentage()
                : new BigDecimal("0.03");

        BigDecimal igtfBaseTotal = BigDecimal.ZERO;
        BigDecimal igtfTotal = BigDecimal.ZERO;

        Map<Integer, BigDecimal> igtfByIndex = new HashMap<>();

        boolean hasUsd = false;

        for (int i = 0; i < saleDTO.getTransactions().size(); i++) {

            SaleTransactionDTO dto = saleDTO.getTransactions().get(i);

            BigDecimal base = dto.getAmountPaid();
            BigDecimal igtf = BigDecimal.ZERO;

            SaleTransaction tx = new SaleTransaction();
            tx.setSale(sale);
            tx.setAmountPaid(base);
            tx.setCurrency(dto.getCurrency());
            tx.setCreatedAt(LocalDateTime.now());
            tx.setPaymentMethod(dto.getPaymentMethod());
            tx.setTransactionType(dto.getTransactionType());
            tx.setReference(dto.getReference());
            tx.setNote(dto.getNote());

            boolean isForeign = dto.getCurrency() == CurrencyCode.USD
                    || dto.getCurrency() == CurrencyCode.EUR;

            boolean applyIgtf =
                    Boolean.TRUE.equals(company.getIgtfEnabled())
                            && Boolean.TRUE.equals(company.getSpecialTaxpayer())
                            && dto.getPaymentMethod() == PaymentMethod.CASH
                            && isForeign;

            // =========================
            // IGTF
            // =========================
            if (applyIgtf) {

                igtfBaseTotal = igtfBaseTotal.add(base);

                igtf = base.multiply(rate)
                        .setScale(2, RoundingMode.HALF_UP);

                igtfTotal = igtfTotal.add(igtf);
            }

            // =========================
            // NETO
            // =========================
            BigDecimal net = base.add(igtf);

            // =========================
            // 🔥 FIX CRÍTICO QUE TE FALTABA
            // =========================
            tx.setAmountInBaseCurrency(base); // <-- SOLUCIÓN DIRECTA

            tx.setIgtfApplied(applyIgtf);
            tx.setIgtfAmount(igtf);
            tx.setNetAmount(net);

            saleTransactionRepository.save(tx);

            igtfByIndex.put(i, igtf);

            if (dto.getCurrency() == CurrencyCode.USD) {
                hasUsd = true;
            }
        }

        return new TransactionSummary(
                hasUsd,
                igtfBaseTotal,
                igtfTotal,
                igtfByIndex
        );
    }
}