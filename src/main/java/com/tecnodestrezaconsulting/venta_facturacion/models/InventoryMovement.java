package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.tecnodestrezaconsulting.venta_facturacion.models.Product;

/*@Entity
@Data
/*public class InventoryMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FIFO link (correcto)
    private Long sourceEntryId;

    private Long entryReferenceId;

    // =========================
    // RELACIONES
    // =========================
    @ManyToOne(optional = false)
    private Product product;

    @ManyToOne
    private ProductVariant variant;

    @ManyToOne
    private UnitOfMeasure unitOfMeasure;

    @ManyToOne
    private InventoryReservation reservation;

    // =========================
    // MOVIMIENTO
    // =========================
    @Column(nullable = false)
    private String type; // ENTRY / EXIT (CONTROLADO EN CÓDIGO)

    @Enumerated(EnumType.STRING)
    private InventorySubtype subtype;

    // =========================
    // DATOS
    // =========================
    @Column(nullable = false)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal unitCost = BigDecimal.ZERO;

    // SOLO PARA EXIT (FIFO COST)
    private BigDecimal totalCost;

    // =========================
    // TRAZABILIDAD
    // =========================
    private String reference;

    private LocalDate date;

    private String reason;

    @Version
    private Long version;
    }*/


@Entity
@Data
public class InventoryMovement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================================================
    // PRODUCTO
    // =========================================================
    @ManyToOne(optional = false)
    private Product product;

    @ManyToOne
    private ProductVariant variant;

    @ManyToOne
    private UnitOfMeasure unitOfMeasure;

    // =========================================================
    // DOCUMENTO ORIGEN (CLAVE ERP)
    // =========================================================

    // 🔥 Compra origen (si aplica)
    @ManyToOne
    private Purchase purchase;

    // 🔥 Venta origen (si aplica)
    @ManyToOne
    private Sale sale;

    // 🔥 Ajuste o reserva origen (opcional)
    /*@ManyToOne
    private InventoryReservation reservation;*/

    // =========================================================
    // FIFO RELACIÓN ENTRE MOVIMIENTOS
    // =========================================================

    // 🔥 Lote origen (FIFO real)
    @ManyToOne
    private InventoryMovement sourceEntry;

    // =========================================================
    // TIPO DE MOVIMIENTO
    // =========================================================

    @Column(nullable = false)
    private String type; // ENTRY / EXIT

    @Enumerated(EnumType.STRING)
    private InventorySubtype subtype;

    // =========================================================
    // CANTIDADES
    // =========================================================

    @Column(nullable = false)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal consumedQuantity = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal unitCost = BigDecimal.ZERO;

    private BigDecimal totalCost;

    // =========================================================
    // FIFO HELPERS
    // =========================================================

    @Transient
    public BigDecimal getAvailableQuantity() {
        return quantity.subtract(consumedQuantity);
    }

    // =========================================================
    // TRAZABILIDAD
    // =========================================================

    private String reference;

    //private String reason;

    @Column(name = "timestamp")
    private LocalDateTime timeStamp;

    @Column(nullable = false)
    private LocalDate date;

    // =========================================================
    // CONTROL CONCURRENCIA
    // =========================================================
    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id")
    private InventoryReservation reservation;

    @ManyToOne
    @JoinColumn(name = "reason_id")
    private InventoryReason reason;

    @Enumerated(EnumType.STRING)
    //@Column(nullable = false)
    private InventoryStatus status;
}
