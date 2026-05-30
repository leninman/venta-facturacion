package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Entity
public class CreditNoteItem {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private CreditNote creditNote;

    @ManyToOne
    private ProductVariant variant;

    private Integer quantity;
    private BigDecimal price;
    private BigDecimal tax;
    private BigDecimal subtotal;
}

