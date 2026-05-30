package com.tecnodestrezaconsulting.venta_facturacion.models;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;
import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*@Entity
@Data
public class Sale {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceNumber;

    private LocalDate date;

    private String reference;

    private String note;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status; // ENUM: / REGISTERED, POSTED, PAID, CANCELLED...

    @Enumerated(EnumType.STRING)
    private PaymentType salePaymentType; // ENUM: CONTADO, CREDITO

    private BigDecimal totalAmount;
    private BigDecimal totalTax;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    private BigDecimal exchangeRate;

}*/

@Entity
@Data
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String invoiceNumber;
    private LocalDate date;
    private String reference;
    private String note;

    @Enumerated(EnumType.STRING)
    private DocumentStatus status;

    @Enumerated(EnumType.STRING)
    private PaymentType salePaymentType;

    @ManyToOne
    private Customer customer;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    // =========================
    // 🔥 NUEVOS CAMPOS FISCALES
    // =========================

    @Column(precision = 19, scale = 8)
    private BigDecimal subtotal;

    @Column(precision = 19, scale = 8)
    private BigDecimal totalDiscount;

    @Column(precision = 19, scale = 8)
    private BigDecimal exemptBase;

    @Column(precision = 19, scale = 8)
    private BigDecimal taxableBase16;

    @Column(precision = 19, scale = 8)
    private BigDecimal taxAmount;

    @Column(precision = 19, scale = 8)
    private BigDecimal total;

    @Column(precision = 19, scale = 8)
    private BigDecimal exchangeRate;
    // =========================
    // MONEDA DOCUMENTO
    // =========================
    @Enumerated(EnumType.STRING)
    private CurrencyCode currency;
    // =========================
    // TOTALES EN VES (SNAPSHOT FISCAL)
    // =========================
    @Column(precision = 19, scale = 8)
    private BigDecimal subtotalVES;

    @Column(precision = 19, scale = 8)
    private BigDecimal taxAmountVES;

    @Column(precision = 19, scale = 8)
    private BigDecimal totalVES;

    //private BigDecimal igtfAmount;

    @Column(precision = 19, scale = 8)
    private BigDecimal grandTotal; // total + IGTF

    @Column(precision = 19, scale = 8)
    private BigDecimal grandTotalVES;

}


