package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.Category;
import com.tecnodestrezaconsulting.venta_facturacion.models.Division;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNameIgnoreCase(String name);
}
