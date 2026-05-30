package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;

@Entity
@Data
public class PurchaseReturnItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "purchase_return_id", nullable = false)
    private PurchaseReturn purchaseReturn;

    @ManyToOne(optional = false)
    private Product product;

    @ManyToOne
    private ProductVariant variant;

    private BigDecimal quantity;

    private BigDecimal unitCost;

    private BigDecimal totalCost;

    @ManyToOne
    private UnitOfMeasure unitOfMeasure;

    private String note;

    // Getters, setters
}