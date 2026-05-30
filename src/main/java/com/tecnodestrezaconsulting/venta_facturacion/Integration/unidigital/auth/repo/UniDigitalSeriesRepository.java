package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.repo;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalSeries;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface UniDigitalSeriesRepository
        extends JpaRepository<UniDigitalSeries, Long> {

    /*Optional<UniDigitalSeries>
    findFirstBySession_ExpiresAtAfterOrderByIdDesc(
            Instant now
    );*/

    Optional<UniDigitalSeries>
    findFirstBySession_ExpiresAtAfterOrderByIdDesc(
            LocalDateTime now
    );

    Optional<UniDigitalSeries> findByStrongId(String strongId);
}
