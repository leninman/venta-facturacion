package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReasonRepository extends JpaRepository<InventoryReason, Long> {

    Optional<InventoryReason> findByCode(String code);

    boolean existsByCode(String code);
}
