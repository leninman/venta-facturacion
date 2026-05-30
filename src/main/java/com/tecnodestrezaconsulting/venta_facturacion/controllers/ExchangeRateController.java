package com.tecnodestrezaconsulting.venta_facturacion.controllers;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.dtos.ExchangeRateResponseDTO;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.services.ExchangeRateService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*@RestController
@RequestMapping("/api/exchange-rates")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    @PostMapping("/sync")
    public ResponseEntity<String> syncRates() {

        exchangeRateService.updateExchangeRates();

        return ResponseEntity.ok(
                "Exchange rates synchronized successfully"
        );
    }
}*/

@RestController
@RequestMapping("/api/exchange-rates")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateService service;

    /**
     * 🔥 Ejecuta scraping manual (para pruebas)
     */
    @PostMapping("/sync")
    public ResponseEntity<String> syncRates() {

        service.updateExchangeRates();

        return ResponseEntity.ok("Exchange rates synchronized successfully");
    }

    /**
     * 📊 Consulta BD (solo lectura)
     */
    @GetMapping("/latest")
    public List<ExchangeRateResponseDTO> latest() {

        return service.getLatestRates();
    }
}
