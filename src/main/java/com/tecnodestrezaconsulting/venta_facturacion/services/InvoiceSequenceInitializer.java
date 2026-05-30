package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.models.InvoiceSequence;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.InvoiceSequenceRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class InvoiceSequenceInitializer {

    private final InvoiceSequenceRepository repository;

    public InvoiceSequenceInitializer(
            InvoiceSequenceRepository repository
    ) {
        this.repository = repository;
    }

    @PostConstruct
    public void init() {

        if (!repository.existsById(1L)) {

            InvoiceSequence seq =
                    new InvoiceSequence(1L, 0L);

            repository.save(seq);
        }
    }
}