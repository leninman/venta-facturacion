package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.PurchaseReturn;
import com.tecnodestrezaconsulting.venta_facturacion.models.PurchaseReturnItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;


public interface PurchaseReturnRepository extends JpaRepository<PurchaseReturn, Long> {
    Optional<PurchaseReturn> findByReturnNumber(String returnNumber);
    PurchaseReturnItem save(PurchaseReturnItem item);


    @Query("""
    SELECT COALESCE(SUM(i.quantity), 0)
    FROM PurchaseReturn pr
    JOIN pr.items i
    WHERE pr.originalPurchase.id = :purchaseId
""")
    BigDecimal sumReturnedQuantityByPurchaseId(@Param("purchaseId") Long purchaseId);
}




