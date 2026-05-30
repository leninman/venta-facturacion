package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.models;

import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "unidigital_invoice_records")
@Data
public class UniDigitalInvoiceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "sale_id", nullable = false, unique = true)
    private Sale sale;

    @Column(name = "unidigital_result", nullable = false, length = 100)
    private String result;

    @Column(name = "has_errors", nullable = false)
    private Boolean hasErrors;

    @Lob
    @Column(name = "information_json")
    private String informationJson;

    @Lob
    @Column(name = "success_json")
    private String successJson;

    @Lob
    @Column(name = "raw_response_json")
    private String rawResponseJson;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // getters y setters
}
