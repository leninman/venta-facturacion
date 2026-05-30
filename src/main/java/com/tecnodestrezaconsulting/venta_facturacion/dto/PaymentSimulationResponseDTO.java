package com.tecnodestrezaconsulting.venta_facturacion.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/*@Data
public class PaymentSimulationResponseDTO {

    private boolean fullyPaid;
    private boolean valid;

    private BigDecimal total;
    private BigDecimal paid;
    private BigDecimal remaining;

    private IgtfCalculationDTO igtf;

    private List<PaymentTransactionDTO> transactions;
}*/

@Data
public class PaymentSimulationResponseDTO {

    private boolean fullyPaid;
    private boolean valid;

    // =========================
    // SALE (BASE REAL)
    // =========================
    private BigDecimal saleTotal;

    // =========================
    // PAYMENTS
    // =========================
    private BigDecimal paid;
    private BigDecimal remaining;

    // =========================
    // IGTF INFO
    // =========================
    private IgtfCalculationDTO igtf;

    // =========================
    // TOTAL FISCAL (SALE + IGTF)
    // =========================
    private BigDecimal grandTotal;

    // =========================
    // DEBUG / TRACE
    // =========================
    private List<PaymentTransactionDTO> transactions;
}
