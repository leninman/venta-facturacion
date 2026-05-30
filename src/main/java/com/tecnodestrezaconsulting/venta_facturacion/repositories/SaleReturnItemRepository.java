package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.SaleReturnItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SaleReturnItemRepository extends JpaRepository<SaleReturnItem, Long> {
}
