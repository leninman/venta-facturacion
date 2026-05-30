package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.repo;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UniDigitalSessionRepository
        extends JpaRepository<UniDigitalSession, Long> {
}