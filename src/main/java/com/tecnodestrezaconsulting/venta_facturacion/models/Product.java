package com.tecnodestrezaconsulting.venta_facturacion.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // =========================
    // CONTROL DE VARIANTES
    // =========================
    @Column(name = "has_variants", nullable = false)
    private boolean hasVariants;

    // =========================
    // DATOS BÁSICOS
    // =========================
    @Column(nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    // =========================
    // CLASIFICACIÓN
    // =========================
    @ManyToOne
    @JoinColumn(name = "division_id")
    @JsonBackReference
    private Division division;

    @ManyToOne
    @JoinColumn(name = "department_id")
    @JsonBackReference
    private Department department;

    @ManyToOne
    @JoinColumn(name = "sector_id")
    @JsonBackReference
    private Sector sector;

    @ManyToOne
    @JoinColumn(name = "category_id")
    @JsonBackReference
    private Category category;

    @ManyToOne
    @JoinColumn(name = "family_id")
    @JsonBackReference
    private Family family;

    @ManyToOne
    @JoinColumn(name = "subfamily_id")
    @JsonBackReference
    private Subfamily subfamily;

    @ManyToOne
    @JoinColumn(name = "product_line_id")
    @JsonBackReference
    private ProductLine productLine;

    @ManyToOne
    @JoinColumn(name = "brand_id")
    @JsonBackReference
    private Brand brand;

    @ManyToOne
    @JoinColumn(name = "unit_of_measure_id")
    @JsonBackReference
    private UnitOfMeasure unitOfMeasure;

    // =========================
    // ESTADO
    // =========================
    @Column(nullable = false)
    private boolean active;

    // =========================
    // AUDITORÍA
    // =========================
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // =========================
    // VARIANTES
    // =========================
    @OneToMany(mappedBy = "product",
            fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<ProductVariant> variants = new HashSet<>();

    // =========================
    // LIFECYCLE
    // =========================
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.active = true;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // =========================
    // VALIDACIÓN DE NEGOCIO
    // =========================
    public void validate() {
        if (!hasVariants && variants != null && !variants.isEmpty()) {
            throw new IllegalStateException(
                    "Producto sin variantes no puede tener variantes asociadas"
            );
        }
    }

    // =========================
    // HELPERS
    // =========================
    public boolean isSimpleProduct() {
        return !hasVariants;
    }

    public boolean isVariantProduct() {
        return hasVariants;
    }
}

