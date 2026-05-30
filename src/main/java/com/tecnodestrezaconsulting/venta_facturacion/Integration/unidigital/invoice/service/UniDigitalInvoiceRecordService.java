package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.repositories.UniDigitalInvoiceRecordRepository;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.dto.response.UniDigitalInvoiceResponse;
import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.models.UniDigitalInvoiceRecord;
import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UniDigitalInvoiceRecordService {

    private final UniDigitalInvoiceRecordRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional
    public UniDigitalInvoiceRecord saveInvoiceResponse(
            Sale sale,
            UniDigitalInvoiceResponse response
    ) {
        if (sale == null) {
            throw new IllegalArgumentException("SALE_REQUIRED");
        }

        if (response == null) {
            throw new IllegalArgumentException("UNIDIGITAL_RESPONSE_REQUIRED");
        }

        UniDigitalInvoiceRecord record = repository.findBySale_Id(sale.getId())
                .orElseGet(UniDigitalInvoiceRecord::new);

        record.setSale(sale);
        record.setResult(response.getResult());
        record.setHasErrors(Boolean.TRUE.equals(response.getHasErrors()));
        record.setInformationJson(toJson(response.getInformation()));
        record.setSuccessJson(toJson(response.getSuccess()));
        record.setRawResponseJson(toJson(response));
        record.setStatus(Boolean.TRUE.equals(response.getHasErrors())
                ? "ERROR"
                : "APPROVED");

        LocalDateTime now = LocalDateTime.now();
        if (record.getCreatedAt() == null) {
            record.setCreatedAt(now);
        }
        record.setUpdatedAt(now);

        return repository.save(record);
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(
                    "UNIDIGITAL_RESPONSE_SERIALIZATION_FAILED",
                    e
            );
        }
    }

    public boolean existsBySaleId(Long saleId) {
        return repository.findBySale_Id(saleId).isPresent();
    }
}
