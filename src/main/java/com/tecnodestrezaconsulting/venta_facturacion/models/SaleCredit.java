package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

/*@Entity
@Data
public class SaleCredit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "sale_id")
    private Sale sale;

    private BigDecimal interestRate;

    private Integer installmentsCount;

    private BigDecimal baseAmount;

    // 🔵 LO MANTENEMOS PARA NO ROMPER TU SISTEMA
    private BigDecimal finalAmount;

    // 🔥 NUEVO (CLAVE PARA CONSISTENCIA REAL)
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal interestAmount;

    // 26.68 = baseAmount + interestAmount
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal accountingFinalAmount;


    // 30.68 = sumatoria real de las cuotas
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal paymentScheduleTotal;*/

@Entity
@Data
public class SaleCredit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "sale_id")
    private Sale sale;

    private BigDecimal interestRate;
    private Integer installmentsCount;

    // 💰 capital real de la venta
    private BigDecimal baseAmount;

    // 📈 interés total calculado UNA sola vez
    private BigDecimal interestAmount;

    // 💳 total financiado (lo que se divide en cuotas)
    private BigDecimal totalCredit;

    // 📊 suma de cuotas (debe ser igual a totalCredit)
    //private BigDecimal paymentScheduleTotal;
}


