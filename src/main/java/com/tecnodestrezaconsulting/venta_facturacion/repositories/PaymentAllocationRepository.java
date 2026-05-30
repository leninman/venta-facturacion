package com.tecnodestrezaconsulting.venta_facturacion.repositories;


import com.tecnodestrezaconsulting.venta_facturacion.models.PaymentAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentAllocationRepository
        extends JpaRepository<PaymentAllocation, Long> {
}