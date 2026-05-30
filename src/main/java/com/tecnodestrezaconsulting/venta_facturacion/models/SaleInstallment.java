package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
public class SaleInstallment {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private Sale sale;

    private Integer installmentNumber;

    private BigDecimal amount;

    private BigDecimal principalAmount;

    private BigDecimal interestAmount;

    private BigDecimal paidAmount = BigDecimal.ZERO;

    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private InstallmentStatus status; // PENDING, PAID, OVERDUE
}
