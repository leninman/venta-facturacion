package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Entity
public class CreditNote {
    @Id
    @GeneratedValue
    private Long id;

    private String reason;
    private LocalDate date;
    private BigDecimal totalAmount;
    private BigDecimal taxAmount;
    private BigDecimal baseAmount;
    private String affectedInvoiceNumber;

    @ManyToOne
    private Sale sale;

    @ManyToOne
    private Purchase purchase;

    @OneToMany(mappedBy = "creditNote", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CreditNoteItem> items;
}