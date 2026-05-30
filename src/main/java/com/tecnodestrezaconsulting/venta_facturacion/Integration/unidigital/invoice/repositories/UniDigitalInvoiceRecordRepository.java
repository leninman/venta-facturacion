package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.models.UniDigitalInvoiceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UniDigitalInvoiceRecordRepository
        extends JpaRepository<UniDigitalInvoiceRecord, Long> {

    Optional<UniDigitalInvoiceRecord> findBySale_Id(Long saleId);
}
