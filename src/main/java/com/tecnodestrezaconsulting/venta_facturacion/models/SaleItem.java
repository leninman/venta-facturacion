package com.tecnodestrezaconsulting.venta_facturacion.models;

import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

/*@Entity
@Data
public class SaleItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Sale sale;

    private Integer lineNumber;

    @ManyToOne
    private Product product;

    @ManyToOne
    private ProductVariant variant;

    @ManyToOne
    private UnitOfMeasure unitOfMeasure;

    private BigDecimal quantity;

    private BigDecimal unitPrice;

    private BigDecimal taxAmount;

    private BigDecimal totalPrice;

    private String note;


}*/

@Entity
@Data
public class SaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Sale sale;

    private Integer lineNumber;

    @ManyToOne
    private Product product;

    @ManyToOne
    private ProductVariant variant;

    @ManyToOne
    private UnitOfMeasure unitOfMeasure;

    private BigDecimal quantity;

    private BigDecimal unitPrice;

    // =========================
    // 🔥 DESCUENTOS (FALTABA)
    // =========================
    private BigDecimal discount;

    // =========================
    // 🔥 BASES FISCALES
    // =========================
    private Boolean isExempt;

    private BigDecimal baseAmount;

    private BigDecimal taxRate;

    private BigDecimal taxAmount;

    private BigDecimal total;

    // =========================
    // SNAPSHOT VES
    // =========================
    private BigDecimal baseAmountVES;
    private BigDecimal discountVES;
    private BigDecimal taxAmountVES;
    private BigDecimal totalVES;


}

