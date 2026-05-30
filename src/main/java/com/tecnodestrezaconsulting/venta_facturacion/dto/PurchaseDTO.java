package com.tecnodestrezaconsulting.venta_facturacion.dto;

import com.tecnodestrezaconsulting.venta_facturacion.models.PaymentType;
import lombok.Data;
import org.w3c.dom.DocumentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class PurchaseDTO {

    private Long id;
    private String invoiceNumber;
    private LocalDate date;
    private String reference;
    private String note;
    private Long supplierId;
    private String supplierName;
    private String supplierRif;
    private PaymentType purchaseType;
    private BigDecimal totalAmount;
    private List<PurchaseItemDTO> items;

}
