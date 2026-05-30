package com.tecnodestrezaconsulting.venta_facturacion.models;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.models.CommercialOffice;
import com.tecnodestrezaconsulting.venta_facturacion.exchange_rate.enums.CurrencyCode;

import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "company_settings")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanySettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre de la empresa
     */
    @Column(nullable = false, length = 200)
    private String businessName;

    /**
     * RIF
     * Ejemplo:
     * J-12345678-9
     */
    @Column(nullable = false, unique = true, length = 30)
    private String rif;

    /**
     * Indica si la empresa es contribuyente especial
     */
    @Column(nullable = false)
    private Boolean specialTaxpayer;

    /**
     * Indica si el sistema debe aplicar IGTF
     */
    @Column(nullable = false)
    private Boolean igtfEnabled;

    /**
     * Porcentaje IGTF
     * Ejemplo:
     * 0.03 = 3%
     */
    @Column(nullable = false, precision = 10, scale = 4)
    private BigDecimal igtfPercentage;

    /**
     * Moneda base del sistema
     * Ejemplo:
     * USD
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private CurrencyCode baseCurrency;

    /**
     * Fecha de creación
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Fecha de actualización
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {

        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {

        this.updatedAt = LocalDateTime.now();
    }

    @Builder.Default
    @OneToMany(mappedBy = "companySettings", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<CommercialOffice> commercialOffices = new java.util.ArrayList<>();
}
