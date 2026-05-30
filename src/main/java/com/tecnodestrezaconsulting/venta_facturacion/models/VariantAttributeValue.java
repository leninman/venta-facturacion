package com.tecnodestrezaconsulting.venta_facturacion.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// === RELACIÓN: Variante tiene muchos valores de atributo ===
@Entity
@Table(name = "variant_attribute_values")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VariantAttributeValue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // → esta es la propiedad a la que hace referencia mappedBy="variant"
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "variant_id")
    @JsonBackReference
    private ProductVariant variant;

    // → esta es la propiedad a la que hace referencia mappedBy="variants"
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "attribute_value_id")
    @JsonBackReference
    private AttributeValue attributeValue;

}