package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "inventory_reservation_consumption")
@Data
public class InventoryReservationConsumption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private InventoryReservation reservation;

    @ManyToOne(optional = false)
    private InventoryReservationDetail reservationDetail;

    @ManyToOne(optional = false)
    private Sale sale;

    @ManyToOne(optional = false)
    private Product product;

    @ManyToOne
    private ProductVariant variant;

    @Column(nullable = false, precision = 38, scale = 2)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (quantity == null) {
            quantity = BigDecimal.ZERO;
        }
    }
}