package com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.schedulers;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.services.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExchangeRateScheduler {

    private final ExchangeRateService service;


    @Scheduled(cron = "0 */30 8-18 * * *")
    public void execute() {

        log.info("Starting BCV scheduler");

        service.updateExchangeRates();

        log.info("BCV scheduler finished");
    }
}
