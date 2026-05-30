package com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.repositories;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.models.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;


public interface ExchangeRateRepository
        extends JpaRepository<ExchangeRate, Long> {

    boolean existsByCurrencyCodeAndRateDate(
            CurrencyCode currencyCode,
            LocalDate rateDate
    );

    Optional<ExchangeRate> findTopByCurrencyCodeOrderByRateDateDesc(
            CurrencyCode currencyCode
    );

    Optional<ExchangeRate> findTopByCurrencyCodeOrderByCreatedAtDesc(
            CurrencyCode currencyCode
    );
}