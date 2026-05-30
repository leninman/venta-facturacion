/*package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.models.*;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DailyPenaltyJob {

    private final SaleInstallmentRepository installmentRepository;
    private final SaleInstallmentPenaltyRepository penaltyRepository;

    private static final BigDecimal DAILY_RATE = new BigDecimal("0.01");

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void generatePenalties() {
        List<SaleInstallment> installments = installmentRepository
                .findByStatus(InstallmentStatus.PENDING);

        LocalDate today = LocalDate.now();

        for (SaleInstallment installment : installments) {

            if (!installment.getDueDate().isBefore(today)) {
                continue;
            }

            if (penaltyRepository.existsByInstallmentAndCalculationDate(
                    installment,
                    today
            )) {
                continue;
            }

            long days = ChronoUnit.DAYS.between(
                    installment.getDueDate(),
                    today
            );

            BigDecimal generated = installment.getAmount()
                    .multiply(DAILY_RATE)
                    .multiply(BigDecimal.valueOf(days))
                    .setScale(2, RoundingMode.HALF_UP);
            SaleInstallmentPenalty penalty = new SaleInstallmentPenalty();
            penalty.setInstallment(installment);
            penalty.setBaseAmount(installment.getAmount());
            penalty.setRate(DAILY_RATE);
            penalty.setOverdueDays((int) days);
            penalty.setGeneratedAmount(generated);
            penalty.setDiscountAmount(BigDecimal.ZERO);
            penalty.setFinalAmount(generated);
            penalty.setCalculationDate(today);
            penalty.setStatus(PenaltyStatus.PENDING);

            penaltyRepository.save(penalty);
        }
    }
}*/

package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.models.InstallmentStatus;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleInstallment;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleInstallmentPenalty;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.SaleInstallmentPenaltyRepository;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.SaleInstallmentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DailyPenaltyJob {

    private final SaleInstallmentRepository installmentRepository;
    private final SaleInstallmentPenaltyRepository penaltyRepository;

    private static final BigDecimal DAILY_RATE = new BigDecimal("0.01");

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void generatePenalties() {

        LocalDate today = LocalDate.now();

        List<SaleInstallment> installments =
                installmentRepository.findByStatus(InstallmentStatus.PENDING);

        for (SaleInstallment installment : installments) {

            if (!installment.getDueDate().isBefore(today)) {
                continue;
            }

            long days = ChronoUnit.DAYS.between(
                    installment.getDueDate(),
                    today
            );

            SaleInstallmentPenalty penalty =
                    penaltyRepository.findByInstallmentId(installment.getId())
                            .orElse(new SaleInstallmentPenalty());

            penalty.setInstallment(installment);
            penalty.setBaseAmount(installment.getAmount());
            penalty.setRate(DAILY_RATE);
            penalty.setOverdueDays((int) days);
            penalty.setCalculationDate(today);

            penalty.setPaidAmount(
                    penalty.getPaidAmount() == null ? BigDecimal.ZERO : penalty.getPaidAmount()
            );

            penalty.setDiscountAmount(
                    penalty.getDiscountAmount() == null ? BigDecimal.ZERO : penalty.getDiscountAmount()
            );

            penalty.recalculate();

            penaltyRepository.save(penalty);
        }
    }
}

