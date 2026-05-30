package com.tecnodestrezaconsulting.venta_facturacion.controllers;

import com.tecnodestrezaconsulting.venta_facturacion.models.InstallmentStatus;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleInstallment;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.SaleInstallmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/installments")
@RequiredArgsConstructor
public class InstallmentController {

    private final SaleInstallmentRepository saleInstallmentRepo;

    @GetMapping("/sale/{saleId}")
    public List<SaleInstallment> getBySale(@PathVariable Long saleId) {

        return saleInstallmentRepo.findBySaleIdAndStatusOrderByDueDateAsc(
                saleId,
                InstallmentStatus.PENDING
        );
    }
}
