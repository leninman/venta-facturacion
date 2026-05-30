package com.tecnodestrezaconsulting.venta_facturacion.repositories;
import com.tecnodestrezaconsulting.venta_facturacion.models.CompanySettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanySettingsRepository
        extends JpaRepository<CompanySettings, Long> {

    Optional<CompanySettings> findFirstByOrderByIdAsc();
}
