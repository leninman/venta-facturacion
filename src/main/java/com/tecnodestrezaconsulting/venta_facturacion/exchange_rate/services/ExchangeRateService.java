package com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.services;

import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.dtos.ExchangeRateDTO;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.dtos.ExchangeRateResponseDTO;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.models.ExchangeRate;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.repositories.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;




/*@Slf4j
@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private final BcvScrapingService scrapingService;
    private final ExchangeRateRepository repository;

    /**
     * JOB: obtiene tasas desde BCV y las guarda en BD
     */
    /*public void updateExchangeRates() {

        List<ExchangeRateDTO> rates = scrapingService.fetchExchangeRates();

        LocalDate today = LocalDate.now();

        for (ExchangeRateDTO dto : rates) {

            processRate(dto, today);
        }
    }

    /**
     * Procesa una sola moneda
     */
   /* private void processRate(ExchangeRateDTO dto, LocalDate today) {

        try {

            Optional<ExchangeRate> last =
                    repository.findTopByCurrencyCodeOrderByRateDateDesc(
                            dto.getCurrencyCode()
                    );

            if (shouldSkip(last, dto, today)) {

                log.info(
                        "No change for {} (rate={})",
                        dto.getCurrencyCode(),
                        dto.getRate()
                );

                return;
            }

            saveRate(dto, today);

        } catch (Exception e) {

            log.error(
                    "Error processing currency {}",
                    dto.getCurrencyCode(),
                    e
            );
        }
    }

    /**
     * Regla para evitar duplicados o cambios innecesarios
     */
   /* private boolean shouldSkip(Optional<ExchangeRate> last,
                               ExchangeRateDTO dto,
                               LocalDate today) {

        if (last.isEmpty()) {
            return false;
        }

        ExchangeRate lastRate = last.get();

        boolean sameValue =
                lastRate.getRate().compareTo(dto.getRate()) == 0;

        boolean sameDay =
                lastRate.getRateDate().equals(today);

        return sameValue && sameDay;
    }

    /**
     * Guarda nueva tasa
     */
    /*private void saveRate(ExchangeRateDTO dto, LocalDate today) {

        ExchangeRate entity = new ExchangeRate();

        entity.setCurrencyCode(dto.getCurrencyCode());
        //entity.setCurrencyDescription(dto.getCurrencyDescription());
        entity.setCurrencyDescription(getDescription(dto.getCurrencyCode()));
        entity.setRate(dto.getRate());
        entity.setRateDate(today);

        repository.save(entity);

        log.info(
                "Saved {} = {}",
                dto.getCurrencyCode(),
                dto.getRate()
        );
    }

    public List<ExchangeRateResponseDTO> getLatestRates() {

        return repository.findAll()
                .stream()
                .map(rate -> ExchangeRateResponseDTO.builder()
                        .currencyCode(rate.getCurrencyCode())
                        .currencyDescription(rate.getCurrencyDescription())
                        .rate(rate.getRate())
                        .build()
                )
                .toList();
    }

    private String getDescription(CurrencyCode currency) {

        return switch (currency) {
            case USD -> "Dólar estadounidense";
            case EUR -> "Euro";
            case CNY -> "Yuan chino";
            case TRY -> "Lira turca";
            case RUB -> "Rublo ruso";
        };
    }
}*/



import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.dtos.ExchangeRateDTO;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.dtos.ExchangeRateResponseDTO;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.models.ExchangeRate;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.repositories.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private final BcvScrapingService scrapingService;
    private final ExchangeRateRepository repository;

    /**
     * Obtiene tasas desde BCV y guarda un nuevo registro
     * solo cuando el valor cambió, aunque sea el mismo día.
     */
    public void updateExchangeRates() {

        List<ExchangeRateDTO> rates = scrapingService.fetchExchangeRates();

        for (ExchangeRateDTO dto : rates) {
            processRate(dto);
        }
    }

    private void processRate(ExchangeRateDTO dto) {

        try {
            Optional<ExchangeRate> last =
                    repository.findTopByCurrencyCodeOrderByCreatedAtDesc(dto.getCurrencyCode());

            if (last.isPresent()) {
                BigDecimal lastRate = last.get().getRate();

                if (lastRate.compareTo(dto.getRate()) == 0) {
                    log.info("No change for {} (rate={})", dto.getCurrencyCode(), dto.getRate());
                    return;
                }
            }

            saveRate(dto);

        } catch (Exception e) {
            log.error("Error processing currency {}", dto.getCurrencyCode(), e);
        }
    }

    private void saveRate(ExchangeRateDTO dto) {

        ExchangeRate entity = new ExchangeRate();
        entity.setCurrencyCode(dto.getCurrencyCode());
        entity.setCurrencyDescription(getDescription(dto.getCurrencyCode()));
        entity.setRate(dto.getRate());
        entity.setRateDate(LocalDate.now());
        entity.setCreatedAt(LocalDateTime.now());

        repository.save(entity);

        log.info("Saved {} = {}", dto.getCurrencyCode(), dto.getRate());
    }

    public List<ExchangeRateResponseDTO> getLatestRates() {
        return repository.findAll()
                .stream()
                .map(rate -> ExchangeRateResponseDTO.builder()
                        .currencyCode(rate.getCurrencyCode())
                        .currencyDescription(rate.getCurrencyDescription())
                        .rate(rate.getRate())
                        .build())
                .toList();
    }

    public BigDecimal getLatestRate(CurrencyCode currency) {

        if (currency == CurrencyCode.VES) {
            return BigDecimal.ONE;
        }

        return repository
                .findTopByCurrencyCodeOrderByCreatedAtDesc(currency)
                .map(ExchangeRate::getRate)
                .orElseThrow(() ->
                        new RuntimeException("Exchange rate not found for " + currency)
                );
    }

    private String getDescription(CurrencyCode currency) {
        return switch (currency) {
            case USD -> "Dólar estadounidense";
            case EUR -> "Euro";
            case CNY -> "Yuan chino";
            case TRY -> "Lira turca";
            case RUB -> "Rublo ruso";
            case VES -> "Bolívar venezolano";
        };
    }


}