package com.tecnodestrezaconsulting.venta_facturacion.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// === VALOR DE ATRIBUTO (Ej: M, Azul) ===
@Entity
@Table(name = "attribute_values")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttributeValue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_id")
    private Attribute attribute;

    @Column(nullable = false)
    private String value;

    // ← mappedBy debe coincidir con el nombre de la propiedad en VariantAttributeValue
    @OneToMany(mappedBy = "attributeValue", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<VariantAttributeValue> variants = new HashSet<>();

    public AttributeValue(Long id, Attribute attribute, String value) {
        this.id = id;
        this.attribute = attribute;
        this.value = value;
    }


}