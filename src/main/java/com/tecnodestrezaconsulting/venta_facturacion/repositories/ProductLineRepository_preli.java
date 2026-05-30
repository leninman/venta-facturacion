package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.Division;
import com.tecnodestrezaconsulting.venta_facturacion.models.ProductLine;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductLineRepository_preli extends JpaRepository<ProductLine, Long> {
    Optional<ProductLine> findByNameIgnoreCase(String name);
}
