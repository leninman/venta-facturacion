package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductBaseRepository_preli extends JpaRepository<Product, Long> {
    Optional<Product> findByCode(String code);
    List<Product> findByNameContainingIgnoreCase(String name);
}
