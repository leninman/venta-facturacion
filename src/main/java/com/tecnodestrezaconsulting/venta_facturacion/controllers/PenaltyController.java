package com.tecnodestrezaconsulting.venta_facturacion.controllers;

import com.tecnodestrezaconsulting.venta_facturacion.dto.ApplyPenaltyDiscountDTO;
import com.tecnodestrezaconsulting.venta_facturacion.services.ApplyPenaltyDiscountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/penalties")
@RequiredArgsConstructor

//aquí negocias la deuda, aplicando un descuento a la penalidad, lo que a su vez reduce el monto final a pagar por el cliente
public class PenaltyController {

    private final ApplyPenaltyDiscountService service;

    @PostMapping("/discount")
    public ResponseEntity<Void> applyDiscount(
            @RequestBody ApplyPenaltyDiscountDTO dto
    ) {
        service.applyDiscount(dto);
        return ResponseEntity.ok().build();
    }
}
