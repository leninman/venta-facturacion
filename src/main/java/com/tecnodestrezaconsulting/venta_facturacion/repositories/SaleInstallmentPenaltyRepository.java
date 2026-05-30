
package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SaleInstallmentPenaltyRepository
        extends JpaRepository<SaleInstallmentPenalty, Long> {

    boolean existsByInstallmentAndCalculationDate(SaleInstallment installment, LocalDate calculationDate);

    List<SaleInstallmentPenalty> findByInstallmentIdAndStatusIn(
            Long installmentId,
            List<PenaltyStatus> statuses
    );

    Optional<SaleInstallmentPenalty> findByInstallmentId(Long installmentId);


}