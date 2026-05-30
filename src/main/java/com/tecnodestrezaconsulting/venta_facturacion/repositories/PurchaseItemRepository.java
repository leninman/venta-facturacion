package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.PurchaseItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseItemRepository extends JpaRepository<PurchaseItem, Long> {

    // Buscar ítems por compra
    List<PurchaseItem> findByPurchaseId(Long purchaseId);

    // Buscar ítems por producto o variante
    List<PurchaseItem> findByProductId(Long productId);

    List<PurchaseItem> findByVariantId(Long variantId);

    @Query("""
            SELECT COALESCE(SUM(pi.quantity), 0)
            FROM PurchaseItem pi
            WHERE pi.purchase.id = :purchaseId
            AND pi.product.id = :productId
            AND (:variantId IS NULL OR pi.variant.id = :variantId)
            """)
    BigDecimal sumQuantityByPurchaseAndProduct(
            @Param("purchaseId") Long purchaseId,
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    @Query("""
                SELECT pi FROM PurchaseItem pi
                WHERE pi.purchase.id = :purchaseId
                  AND pi.product.id = :productId
                  AND (
                        (:variantId IS NULL AND pi.variant IS NULL)
                        OR
                        (:variantId IS NOT NULL AND pi.variant.id = :variantId)
                      )
            """)
    Optional<PurchaseItem> findByPurchaseAndProductAndVariant(
            @Param("purchaseId") Long purchaseId,
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );


    @Query("""
            SELECT CASE WHEN COUNT(i) = 0 THEN true ELSE false END
            FROM PurchaseItem i
            WHERE i.purchase.id = :purchaseId
            AND i.receivedQuantity < i.quantity
            """)
    boolean areAllItemsFullyReceived(@Param("purchaseId") Long purchaseId);
}