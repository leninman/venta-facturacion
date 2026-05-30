package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.Division;
import com.tecnodestrezaconsulting.venta_facturacion.models.Subfamily;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubfamilyRepository extends JpaRepository<Subfamily, Long> {
    Optional<Subfamily> findByNameIgnoreCase(String name);
}
