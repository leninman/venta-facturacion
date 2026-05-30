package com.tecnodestrezaconsulting.venta_facturacion.repositories;


import com.tecnodestrezaconsulting.venta_facturacion.models.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}


