package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.dto.RegisterPaymentDTO;
import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RegisterPaymentService {

    private final SaleRepository saleRepository;
    private final SaleInstallmentRepository installmentRepository;
    private final SaleInstallmentPenaltyRepository penaltyRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentAllocationRepository allocationRepository;

    @Transactional
    public void register(RegisterPaymentDTO dto) {

        if (dto == null || dto.getSaleId() == null) {
            throw new IllegalArgumentException("INVALID_PAYMENT");
        }

        if (dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("INVALID_AMOUNT");
        }

        Sale sale = saleRepository.findById(dto.getSaleId())
                .orElseThrow(() -> new IllegalArgumentException("SALE_NOT_FOUND"));

        Payment payment = new Payment();
        payment.setSale(sale);
        payment.setAmount(dto.getAmount());
        payment.setPaymentDate(LocalDateTime.now());
        payment.setReference(dto.getReference());
        payment.setNote(dto.getNote());

        payment = paymentRepository.save(payment);

        BigDecimal remaining = dto.getAmount();

        List<SaleInstallment> installments =
                installmentRepository.findBySaleIdAndStatusOrderByDueDateAsc(
                        sale.getId(),
                        InstallmentStatus.PENDING
                );

        // =====================================================
        // VALIDAR QUE EL PAGO NO SUPERE LA DEUDA TOTAL
        // =====================================================

        BigDecimal totalInstallmentsPending = installments.stream()
                .map(i -> i.getAmount().subtract(i.getPaidAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPenaltiesPending = installments.stream()

                .flatMap(i ->
                        penaltyRepository.findByInstallmentIdAndStatusIn(
                                i.getId(),
                                List.of(
                                        PenaltyStatus.PENDING,
                                        PenaltyStatus.PARTIAL
                                )
                        ).stream()
                )

                .map(p ->
                        p.getGeneratedAmount()
                                .subtract(p.getPaidAmount())
                                .subtract(p.getDiscountAmount())
                )

                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDebt =
                totalInstallmentsPending.add(totalPenaltiesPending);

        if (dto.getAmount().compareTo(totalDebt) > 0) {

            throw new IllegalArgumentException(
                    "PAYMENT_EXCEEDS_TOTAL_DEBT"
            );
        }

        for (SaleInstallment installment : installments) {

            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            // =====================================================
            // 1. PAGAR MORAS
            // =====================================================
            List<SaleInstallmentPenalty> penalties =
                    penaltyRepository.findByInstallmentIdAndStatusIn(
                            installment.getId(),
                            List.of(PenaltyStatus.PENDING, PenaltyStatus.PARTIAL)
                    );

            penalties.sort(Comparator.comparing(SaleInstallmentPenalty::getCalculationDate));

            for (SaleInstallmentPenalty penalty : penalties) {

                if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                    break;
                }

                BigDecimal remainingPenalty =
                        penalty.getGeneratedAmount()
                                .subtract(penalty.getPaidAmount())
                                .subtract(penalty.getDiscountAmount());

                if (remainingPenalty.compareTo(BigDecimal.ZERO) <= 0) {
                    continue;
                }

                BigDecimal pay = remaining.min(remainingPenalty);
                remaining = remaining.subtract(pay);

                penalty.setPaidAmount(
                        penalty.getPaidAmount().add(pay)
                );

                // 🔥 recalculo ERP correcto
                penalty.recalculate();

                penaltyRepository.save(penalty);

                PaymentAllocation allocation = new PaymentAllocation();
                allocation.setPayment(payment);
                allocation.setPenalty(penalty);
                allocation.setAmount(pay);
                allocation.setType(AllocationType.PENALTY);

                allocationRepository.save(allocation);
            }

            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }

            // =====================================================
            // 2. PAGAR CUOTA
            // =====================================================
            BigDecimal installmentDebt =
                    installment.getAmount().subtract(installment.getPaidAmount());

            if (installmentDebt.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal installmentPay = remaining.min(installmentDebt);
            remaining = remaining.subtract(installmentPay);

            installment.setPaidAmount(
                    installment.getPaidAmount().add(installmentPay)
            );

            if (installment.getPaidAmount().compareTo(installment.getAmount()) >= 0) {
                installment.setStatus(InstallmentStatus.PAID);
            } else {
                installment.setStatus(InstallmentStatus.PENDING);
            }

            installmentRepository.save(installment);

            PaymentAllocation allocation = new PaymentAllocation();
            allocation.setPayment(payment);
            allocation.setInstallment(installment);
            allocation.setAmount(installmentPay);
            allocation.setType(AllocationType.PRINCIPAL);

            allocationRepository.save(allocation);
        }
    }
}