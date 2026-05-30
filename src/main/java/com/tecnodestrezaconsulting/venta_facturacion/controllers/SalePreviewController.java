package com.tecnodestrezaconsulting.venta_facturacion.controllers;

import com.tecnodestrezaconsulting.venta_facturacion.dto.PaymentSimulationRequestDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.PaymentSimulationResponseDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SalePreviewRequestDTO;
import com.tecnodestrezaconsulting.venta_facturacion.dto.SalePreviewResponseDTO;
import com.tecnodestrezaconsulting.venta_facturacion.services.PaymentCalculationService;
import com.tecnodestrezaconsulting.venta_facturacion.services.SaleCalculatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sales")
@CrossOrigin(origins = "http://127.0.0.1:5500")
@RequiredArgsConstructor
public class SalePreviewController {

    private final SaleCalculatorService calculatorService;
    private final PaymentCalculationService paymentService;

    @PostMapping("/preview")
    public SalePreviewResponseDTO preview(
            @RequestBody SalePreviewRequestDTO request
    ) {
        return calculatorService.calculatePreview(request);
    }

    @PostMapping("/payment-simulation")
    public PaymentSimulationResponseDTO payment(
            @RequestBody PaymentSimulationRequestDTO request
    ) {
        return paymentService.calculate(request);
    }
}