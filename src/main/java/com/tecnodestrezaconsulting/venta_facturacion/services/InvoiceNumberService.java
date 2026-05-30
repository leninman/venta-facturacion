package com.tecnodestrezaconsulting.venta_facturacion.services;

import com.tecnodestrezaconsulting.venta_facturacion.models.InvoiceSequence;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.InvoiceSequenceRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class InvoiceNumberService {

    private final InvoiceSequenceRepository repository;

    public InvoiceNumberService(
            InvoiceSequenceRepository repository
    ) {
        this.repository = repository;
    }

    @Transactional
    public Long nextInvoiceNumber() {

        InvoiceSequence seq =
                repository.findByIdForUpdate(1L)
                        .orElseThrow();

        Long next = seq.getCurrentValue() + 1;

        seq.setCurrentValue(next);

        repository.save(seq);

        return next;
    }
}
