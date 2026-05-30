package com.tecnodestrezaconsulting.venta_facturacion.controllers;

import com.tecnodestrezaconsulting.venta_facturacion.dto.RegisterPaymentDTO;
import com.tecnodestrezaconsulting.venta_facturacion.services.RegisterPaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final RegisterPaymentService registerPaymentService;

    @PostMapping
    public ResponseEntity<Void> register(@RequestBody RegisterPaymentDTO dto) {

        registerPaymentService.register(dto);

        return ResponseEntity.ok().build();
    }
}