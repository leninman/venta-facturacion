package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String entity;         // Ej: "PRODUCT"
    private Long entityId;         // ID del producto
    private String action;         // CREATE, UPDATE, DELETE
    private String reason;         // Opcional para DELETE
    private String performedBy;    // usuario actual
    private LocalDateTime timestamp = LocalDateTime.now();
    @PrePersist
    public void prePersist() {
        this.timestamp = LocalDateTime.now();
    }


    public AuditLog(String product, Long productId, String delete, String reason, String username) {
        this.entity = product;
        this.entityId = productId;
        this.action = delete;
        this.reason = reason;
        this.performedBy = username;

    }
}

