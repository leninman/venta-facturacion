package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.ProductVariant;
import com.tecnodestrezaconsulting.venta_facturacion.models.VariantAttributeValue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface VariantAttributeValueRepository extends JpaRepository<VariantAttributeValue, Long> {
    // Trae todos los VariantAttributeValue para un conjunto de variantes
    List<VariantAttributeValue> findByVariantIn(Collection<ProductVariant> variants);
}
