package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Data
public class CustomerAccount {

    @Id
    @GeneratedValue
    private Long id;

    private Long customerId;

    private BigDecimal totalDebt = BigDecimal.ZERO;

    private BigDecimal paidAmount = BigDecimal.ZERO;

    private BigDecimal balance = BigDecimal.ZERO;
}
