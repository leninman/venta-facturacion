package com.tecnodestrezaconsulting.venta_facturacion.services;


import com.tecnodestrezaconsulting.venta_facturacion.dto.ApplyPenaltyDiscountDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.SaleInstallmentPenaltyRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/*@Service
@RequiredArgsConstructor
public class ApplyPenaltyDiscountService {

    private final SaleInstallmentPenaltyRepository penaltyRepository;

    @Transactional
    public void applyDiscount(ApplyPenaltyDiscountDTO dto) {

        SaleInstallmentPenalty penalty = penaltyRepository.findById(dto.getPenaltyId())
                .orElseThrow(() -> new IllegalArgumentException("PENALTY_NOT_FOUND"));

        if (dto.getDiscountAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("INVALID_DISCOUNT");
        }
        if (dto.getDiscountAmount().compareTo(penalty.getGeneratedAmount()) > 0) {
            throw new IllegalArgumentException("DISCOUNT_EXCEEDS_PENALTY");
        }

        penalty.setDiscountAmount(dto.getDiscountAmount());

        BigDecimal finalAmount = penalty.getGeneratedAmount()
                .subtract(dto.getDiscountAmount());

        penalty.setFinalAmount(finalAmount);

        if (finalAmount.compareTo(BigDecimal.ZERO) == 0) {
            penalty.setStatus(PenaltyStatus.WAIVED);
        }

        penalty.setNote(dto.getNote());

        penaltyRepository.save(penalty);
    }
}*/



import com.tecnodestrezaconsulting.venta_facturacion.dto.ApplyPenaltyDiscountDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.SaleInstallmentPenaltyRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ApplyPenaltyDiscountService {

    private final SaleInstallmentPenaltyRepository penaltyRepository;

    @Transactional
    public void applyDiscount(ApplyPenaltyDiscountDTO dto) {

        if (dto == null || dto.getPenaltyId() == null) {
            throw new IllegalArgumentException("INVALID_REQUEST");
        }

        SaleInstallmentPenalty penalty = penaltyRepository.findById(dto.getPenaltyId())
                .orElseThrow(() -> new IllegalArgumentException("PENALTY_NOT_FOUND"));

        if (dto.getDiscountAmount() == null
                || dto.getDiscountAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("INVALID_DISCOUNT");
        }

        // =====================================================
        // DISPONIBLE REAL PARA DESCUENTO (ERP CLÁSICO)
        // =====================================================
        BigDecimal availableToDiscount =
                penalty.getGeneratedAmount()
                        .subtract(penalty.getPaidAmount())
                        .subtract(penalty.getDiscountAmount());

        if (dto.getDiscountAmount().compareTo(availableToDiscount) > 0) {
            throw new IllegalArgumentException("DISCOUNT_EXCEEDS_AVAILABLE_PENALTY");
        }

        // =====================================================
        // APLICAR DESCUENTO
        // =====================================================
        penalty.setDiscountAmount(
                penalty.getDiscountAmount().add(dto.getDiscountAmount())
        );

        // =====================================================
        // RECALCULO DIRECTO (SIN MÉTODOS INVENTADOS)
        // =====================================================
        BigDecimal remaining =
                penalty.getGeneratedAmount()
                        .subtract(penalty.getPaidAmount())
                        .subtract(penalty.getDiscountAmount());

        // =====================================================
        // ESTADO ERP
        // =====================================================
        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            penalty.setStatus(PenaltyStatus.WAIVED);
        }

        penalty.setNote(dto.getNote());

        penaltyRepository.save(penalty);
    }
}