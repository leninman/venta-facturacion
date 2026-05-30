package com.tecnodestrezaconsulting.venta_facturacion.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "invoice_sequence")
public class InvoiceSequence {

    @Id
    private Long id;

    @Column(name = "current_value", nullable = false)
    private Long currentValue;

    public InvoiceSequence() {
    }

    public InvoiceSequence(Long id, Long currentValue) {
        this.id = id;
        this.currentValue = currentValue;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(Long currentValue) {
        this.currentValue = currentValue;
    }
}