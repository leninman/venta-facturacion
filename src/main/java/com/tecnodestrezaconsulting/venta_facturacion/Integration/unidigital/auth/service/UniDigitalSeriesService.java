package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.service;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.repo.UniDigitalSeriesRepository;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.auth.models.UniDigitalSeries;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class UniDigitalSeriesService {

    private final UniDigitalSeriesRepository repository;

    public UniDigitalSeries getActiveSeries() {

        return repository
                /*.findFirstBySession_ExpiresAtAfterOrderByIdDesc(
                        Instant.now()
                )*/
                .findFirstBySession_ExpiresAtAfterOrderByIdDesc(
                        LocalDateTime.from(LocalDateTime.now())
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "ACTIVE_UNIDIGITAL_SERIES_NOT_FOUND"
                        )
                );
    }

    public String getActiveStrongId() {

        return getActiveSeries()
                .getStrongId();
    }
}
