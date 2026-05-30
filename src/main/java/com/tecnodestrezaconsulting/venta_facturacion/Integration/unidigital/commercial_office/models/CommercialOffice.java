package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.models;

import com.tecnodestrezaconsulting.venta_facturacion.models.CompanySettings;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "commercial_offices",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_commercial_office_strong_id", columnNames = "strong_id")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommercialOffice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * ID interno de UniDigital
     */
    @Column(name = "remote_id")
    private Long remoteId;

    @Column(name = "strong_id", nullable = false, unique = true, length = 100)
    private String strongId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 255)
    private String address;

    @Column(length = 150)
    private String municipality;

    @Column(length = 150)
    private String state;

    /**
     * Fecha creada en UniDigital
     */
    @Column(name = "source_created_at")
    private LocalDateTime sourceCreatedAt;

    @Column(name = "source_created_by", length = 150)
    private String sourceCreatedBy;

    /**
     * Relación con tu configuración de empresa
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_settings_id", nullable = false)
    private CompanySettings companySettings;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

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
}
