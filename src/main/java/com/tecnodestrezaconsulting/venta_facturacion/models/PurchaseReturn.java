package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
@Entity
public class PurchaseReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String returnNumber; // opcional: número de la devolución

    private String note;

    @Enumerated(EnumType.STRING)
    private InventorySubtype status;

    private LocalDate date;

    @ManyToOne(optional = false)
    private Supplier supplier;

    @OneToMany(mappedBy = "purchaseReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseReturnItem> items = new ArrayList<>();

    private String reason;

    private BigDecimal totalAmount;

    private String reference;

    /*@OneToOne*/
    @ManyToOne
    @JoinColumn(name = "original_purchase_id")
    private Purchase originalPurchase;

}
