package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.repo;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UniDigitalTemplateRepository
        extends JpaRepository<UniDigitalTemplate, Long> {

    Optional<UniDigitalTemplate> findByName(String name);
}
