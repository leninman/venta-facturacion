package com.tecnodestrezaconsulting.venta_facturacion.repositories;


import com.tecnodestrezaconsulting.venta_facturacion.models.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}
