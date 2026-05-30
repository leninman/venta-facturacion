/*package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.models.InstallmentPlan;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
public class InstallmentCalculator {


    public List<InstallmentPlan> calculate(
            BigDecimal baseAmount,
            BigDecimal interestRate,
            int installments
    ) {

        if (baseAmount == null || baseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("INVALID_BASE_AMOUNT");
        }

        BigDecimal interest = baseAmount
                .multiply(interestRate)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalCredit = baseAmount.add(interest);

        // =========================
        // PRINICPAL FIJO POR CUOTA
        // =========================
        BigDecimal principalPerInstallment = baseAmount
                .divide(BigDecimal.valueOf(installments), 2, RoundingMode.DOWN);

        BigDecimal interestPerInstallment = interest
                .divide(BigDecimal.valueOf(installments), 2, RoundingMode.DOWN);

        List<InstallmentPlan> result = new ArrayList<>();

        BigDecimal principalAccumulated = BigDecimal.ZERO;

        for (int i = 1; i <= installments; i++) {

            BigDecimal principal;
            BigDecimal interestPart = interestPerInstallment;

            BigDecimal amount;

            if (i == installments) {

                // 🔥 AJUSTE FINAL PRINCIPAL
                principal = baseAmount.subtract(principalAccumulated);

                amount = principal.add(interestPart);

            } else {

                principal = principalPerInstallment;
                principalAccumulated = principalAccumulated.add(principal);

                amount = principal.add(interestPart);
            }

            result.add(new InstallmentPlan(
                    i,
                    amount,
                    principal,
                    interestPart
            ));
        }

        return result;
    }

}*/

/*EL CODIGO ANTERIOR QUE FUNCIONABA BIEN HASTA AHORA*/

package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.models.InstallmentPlan;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
public class InstallmentCalculator {

    public List<InstallmentPlan> calculate(
            BigDecimal baseAmount,
            BigDecimal interestRate,
            int installments
    ) {
        if (baseAmount == null || baseAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("INVALID_BASE_AMOUNT");
        }

        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("INVALID_INTEREST_RATE");
        }

        if (installments <= 0) {
            throw new IllegalArgumentException("INVALID_INSTALLMENTS");
        }

        BigDecimal interest = baseAmount
                .multiply(interestRate)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal principalPerInstallment = baseAmount
                .divide(BigDecimal.valueOf(installments), 2, RoundingMode.DOWN);

        BigDecimal interestPerInstallment = interest
                .divide(BigDecimal.valueOf(installments), 2, RoundingMode.DOWN);

        List<InstallmentPlan> result = new ArrayList<>();
        BigDecimal principalAccumulated = BigDecimal.ZERO;

        for (int i = 1; i <= installments; i++) {
            BigDecimal principal;
            BigDecimal interestPart = interestPerInstallment;
            BigDecimal amount;

            if (i == installments) {
                principal = baseAmount.subtract(principalAccumulated);
                amount = principal.add(interestPart);
            } else {
                principal = principalPerInstallment;
                principalAccumulated = principalAccumulated.add(principal);
                amount = principal.add(interestPart);
            }

            result.add(new InstallmentPlan(i, amount, principal, interestPart));
        }

        return result;
    }
}