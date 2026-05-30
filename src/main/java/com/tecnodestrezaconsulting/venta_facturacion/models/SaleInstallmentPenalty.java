/*package com.tecnodestrezaconsulting.venta_facturacion.models;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sale_installment_penalty")
@Getter
@Setter
public class SaleInstallmentPenalty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "installment_id", nullable = false)
    private SaleInstallment installment;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal baseAmount;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal rate;
    @Column(nullable = false)
    private Integer overdueDays;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal generatedAmount;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal finalAmount;

    @Column(nullable = false)
    private LocalDate calculationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PenaltyStatus status;

    private String note;
}*/

package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Data
public class SaleInstallmentPenalty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private SaleInstallment installment;

    private BigDecimal baseAmount;      // monto de la cuota
    private BigDecimal rate;            // tasa diaria o mensual

    private Integer overdueDays;        // días de atraso

    private BigDecimal generatedAmount; // mora calculada (BASE ERP)

    private BigDecimal paidAmount = BigDecimal.ZERO;
    private BigDecimal discountAmount = BigDecimal.ZERO;

    private BigDecimal finalAmount;     // saldo pendiente

    private LocalDate calculationDate;

    @Enumerated(EnumType.STRING)
    private PenaltyStatus status;

    private String note;

    public void recalculate() {

        if (baseAmount == null || rate == null || overdueDays == null) {
            return;
        }

        this.generatedAmount = baseAmount
                .multiply(rate)
                .multiply(BigDecimal.valueOf(overdueDays))
                .setScale(2, RoundingMode.HALF_UP);

        this.finalAmount = generatedAmount
                .subtract(discountAmount == null ? BigDecimal.ZERO : discountAmount)
                .subtract(paidAmount == null ? BigDecimal.ZERO : paidAmount)
                .setScale(2, RoundingMode.HALF_UP);

        if (finalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            this.status = PenaltyStatus.PAID;
            this.finalAmount = BigDecimal.ZERO;
        } else if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.status = PenaltyStatus.PARTIAL;
        } else {
            this.status = PenaltyStatus.PENDING;
        }
    }
}
