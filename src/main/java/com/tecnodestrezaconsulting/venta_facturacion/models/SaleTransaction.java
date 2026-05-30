package com.tecnodestrezaconsulting.venta_facturacion.models;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;

/*@Entity
@Table(name = "sale_transactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Venta asociada
     */
    /*@ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    /**
     * PAYMENT / REFUND / ADJUSTMENT
     */
    /*@Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SaleTransactionType transactionType;

    /**
     * CASH / TRANSFER / CARD / ZELLE / PAGOMOVIL
     */
    /*@Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    /**
     * USD / VES / EUR
     */
    /*@Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CurrencyCode currency;

    /**
     * Monto pagado en la moneda original
     * Ejemplo:
     * 3248 VES
     */
   /* @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal amountPaid;

    /**
     * Tasa BCV utilizada
     * Ejemplo:
     * 40.00
     */
    /*@Column(precision = 19, scale = 8)
    private BigDecimal exchangeRate;

    /**
     * Tasa exacta utilizada al momento de la transacción.
     * Se guarda como snapshot histórico para auditoría.
     *
     * Ejemplo:
     * 40.00
     */
    /*@Column(name = "exchange_rate_used", precision = 19, scale = 8)
    private BigDecimal exchangeRateUsed;

    /**
     * Fecha de la tasa utilizada.
     *
     * Ejemplo:
     * 2026-05-13
     */
    /*@Column(name = "exchange_rate_date")
    private LocalDate exchangeRateDate;

    /**
     * Monto convertido a moneda base (USD)
     * Ejemplo:
     * 81.20 USD
     */
    /*@Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal amountInBaseCurrency;

    /**
     * IGTF aplicado a la transacción.
     *
     * Ejemplo:
     * 3.00
     */
    /*@Column(name = "igtf_amount", precision = 19, scale = 8)
    private BigDecimal igtfAmount;

    /**
     * Indica si la transacción generó IGTF.
     */
    /*@Column(name = "igtf_applied")
    private Boolean igtfApplied;

    /**
     * BCV / MANUAL
     */
    /*@Column(length = 50)
    private String exchangeRateSource;

    /**
     * Referencia opcional:
     * nro transferencia, lote POS, etc
     */
    /*@Column(length = 100)
    private String reference;

    /**
     * Observaciones
     */
    /*@Column(length = 500)
    private String note;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {

        this.createdAt = LocalDateTime.now();
    }
}*/

@Entity
@Table(name = "sale_transactions")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @Enumerated(EnumType.STRING)
    private SaleTransactionType transactionType;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    private CurrencyCode currency;

    // =========================
    // 💰 DINERO REAL ENTREGADO
    // =========================
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal amountPaid;

    @Column(precision = 19, scale = 8)
    private BigDecimal exchangeRate;

    @Column(precision = 19, scale = 8)
    private BigDecimal exchangeRateUsed;

    private LocalDate exchangeRateDate;

    // =========================
    // 💵 CONVERSIÓN
    // =========================
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal amountInBaseCurrency;

    // =========================
    // 🔥 IGTF
    // =========================
    @Column(precision = 19, scale = 8)
    private BigDecimal igtfAmount;

    private Boolean igtfApplied;

    // =========================
    // 🔥 NETO REAL (FALTABA)
    // =========================
    @Column(nullable = false, precision = 19, scale = 8)
    private BigDecimal netAmount;

    private String exchangeRateSource;
    private String reference;
    private String note;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }


}