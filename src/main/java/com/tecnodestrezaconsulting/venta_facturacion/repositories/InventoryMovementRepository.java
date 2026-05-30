package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryMovement;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryMovementRepository extends JpaRepository<InventoryMovement, Long> {

    // =========================================================
    // LAST MOVEMENT
    // =========================================================
    @Query("""
                SELECT m FROM InventoryMovement m
                WHERE m.variant.id = :variantId
                ORDER BY m.date DESC, m.id DESC
            """)
    List<InventoryMovement> findLastMovementList(@Param("variantId") Long variantId);

    default InventoryMovement findLastMovement(Long variantId) {
        List<InventoryMovement> list = findLastMovementList(variantId);
        return list.isEmpty() ? null : list.get(0);
    }

    // =========================================================
    // FIFO ENTRIES
    // =========================================================
    /*@Query("""
                SELECT e
                FROM InventoryMovement e
                WHERE e.type = 'ENTRY'
                AND e.product.id = :productId
                AND (:variantId IS NULL OR e.variant.id = :variantId)
                ORDER BY e.date ASC, e.id ASC
            """)
    List<InventoryMovement> findEntriesFIFO(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/
    /*LO QUE TENIA ANTES*/
    /*@Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT e
                FROM InventoryMovement e
                WHERE e.type = 'ENTRY'
                AND e.product.id = :productId
                AND (:variantId IS NULL OR e.variant.id = :variantId)
                ORDER BY e.date ASC, e.id ASC
            """)
    List<InventoryMovement> findEntriesFIFOForUpdate(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/

    /*ANTERIOR; QUE FUNCIONABA HASTA CIERTO PUNTO*/
    /*@Query("""
            SELECT m
            FROM InventoryMovement m
            WHERE m.type = 'ENTRY'
            AND m.product.id = :productId
            AND (:variantId IS NULL OR m.variant.id = :variantId)
            AND (COALESCE(m.consumedQuantity, 0) < m.quantity)
            ORDER BY m.date ASC, m.id ASC
            """)
    List<InventoryMovement> findEntriesFIFOForUpdate(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/

    /*VERSION MEJORADA*/

    @Query("""
                SELECT m
                FROM InventoryMovement m
                WHERE m.type = 'ENTRY'
                  AND m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
                  AND m.status = com.tecnodestrezaconsulting.venta_facturacion.models.InventoryStatus.AVAILABLE
                ORDER BY m.date ASC, m.id ASC
            """)
    List<InventoryMovement> findEntriesFIFOForUpdate(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    // =========================================================
    // CONSUMO POR ENTRY (FIFO CORE)
    // =========================================================
    /*@Query("""
                SELECT COALESCE(SUM(m.quantity), 0)
                FROM InventoryMovement m
                WHERE m.type = 'EXIT'
                AND m.sourceEntry.id = :entryId
            """)
    BigDecimal sumConsumedByEntry(@Param("entryId") Long entryId);*/

    // =========================================================
    // RESERVA POR ENTRY (YA NO ACTIVE → SOLO RESERVED)
    // =========================================================
    /*@Query("""
                SELECT COALESCE(SUM(d.reservedQuantity), 0)
                FROM InventoryReservationDetail d
                WHERE d.entry.id = :entryId
                AND d.reservation.status = 'RESERVED'
            """)
    BigDecimal sumReservedByEntry(@Param("entryId") Long entryId);*/

    // =========================================================
    // AVAILABLE STOCK FIFO (VERSIÓN LIMPIA)
    // =========================================================
    /*@Query("""
                SELECT m
                FROM InventoryMovement m
                WHERE m.type = 'ENTRY'
                AND m.product.id = :productId
                AND (:variantId IS NULL OR m.variant.id = :variantId)
                AND (m.quantity - COALESCE((
                    SELECT SUM(e.quantity)
                    FROM InventoryMovement e
                    WHERE e.type = 'EXIT'
                    AND e.sourceEntry.id = m.id
                ), 0)) > 0
                ORDER BY m.date ASC, m.id ASC
            """)
    List<InventoryMovement> findAvailableStockFIFO(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/

    // =========================================================
    // AVAILABLE STOCK FIFO (VERSIÓN LIMPIA), PERO MEJORADA
    // =========================================================
    @Query("""
                SELECT m
                FROM InventoryMovement m
                WHERE m.type = 'ENTRY'
                AND m.status = 'AVAILABLE'
                AND m.product.id = :productId
                AND (:variantId IS NULL OR m.variant.id = :variantId)
                AND (m.quantity - COALESCE((
                    SELECT SUM(e.quantity)
                    FROM InventoryMovement e
                    WHERE e.type = 'EXIT'
                    AND e.sourceEntry.id = m.id
                ), 0)) > 0
                ORDER BY m.date ASC, m.id ASC
            """)
    List<InventoryMovement> findAvailableStockFIFO(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );


    // =========================================================
    // LOCK PRODUCT
    // =========================================================
    /*@Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT m
                FROM InventoryMovement m
                WHERE m.product.id = :productId
            """)
    List<InventoryMovement> lockByProduct(@Param("productId") Long productId);*/


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT m
                FROM InventoryMovement m
                WHERE m.product.id = :productId
                AND m.type = 'ENTRY'
                ORDER BY m.date ASC, m.id ASC
            """)
    List<InventoryMovement> lockByProduct(@Param("productId") Long productId);


    // =========================================================
    // PURCHASE RECEIPT
    // =========================================================
    /*@Query("""
                SELECT COALESCE(SUM(im.quantity), 0)
                FROM InventoryMovement im
                WHERE im.type = 'ENTRY'
                AND im.subtype = 'PURCHASE_RECEIPT'
                AND im.sourceEntry.purchase.id = :purchaseId
                AND im.product.id = :productId
                AND (:variantId IS NULL OR im.variant.id = :variantId)
            """)
    BigDecimal sumReceivedByPurchase(
            @Param("purchaseId") Long purchaseId,
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/

    // =========================================================
    // EXIT FIFO
    // =========================================================
    /*@Query("""
                SELECT m
                FROM InventoryMovement m
                WHERE m.type = 'EXIT'
                AND m.product.id = :productId
                AND (:variantId IS NULL OR m.variant.id = :variantId)
                ORDER BY m.date ASC, m.id ASC
            """)
    List<InventoryMovement> findExitsByProductAndVariant(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/

    // =========================================================
    // AVAILABLE ENTRIES (VERSIÓN FINAL FIFO REAL)
    // =========================================================


    // =========================================================
    // COMMITTED SALES
    // =========================================================
    /*@Query("""
                SELECT COALESCE(SUM(i.quantity), 0)
                FROM InventoryMovement i
                WHERE i.product.id = :productId
                AND (:variantId IS NULL OR i.variant.id = :variantId)
                AND i.type = 'EXIT'
                AND i.reason = 'SALE_ORDER'
                AND i.sourceEntry IS NULL
            """)
    BigDecimal sumCommittedSales(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    @Query("""
            SELECT COALESCE(SUM(m.quantity), 0)
            FROM InventoryMovement m
            WHERE m.type = 'ENTRY'
            AND m.product.id = :productId
            AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    BigDecimal sumEntries(Long productId, Long variantId);

    @Query("""
            SELECT COALESCE(SUM(m.quantity), 0)
            FROM InventoryMovement m
            WHERE m.type = 'EXIT'
            AND m.product.id = :productId
            AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    BigDecimal sumExits(Long productId, Long variantId);*/

    @Query("""            
                SELECT m
                FROM InventoryMovement m
                WHERE m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
                  AND m.type = 'ENTRY'
                ORDER BY m.date ASC, m.id ASC
            """)
    List<InventoryMovement> findAvailableEntriesFIFOReal(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );


    @Query("""
                SELECT COALESCE(SUM(m.quantity), 0)
                FROM InventoryMovement m
                WHERE m.type = 'ENTRY'
                  AND m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    BigDecimal sumEntries(Long productId, Long variantId);


    @Query("""
                SELECT COALESCE(SUM(m.quantity), 0)
                FROM InventoryMovement m
                WHERE m.type = 'EXIT'
                  AND m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    BigDecimal sumExits(Long productId, Long variantId);

    /* ESTA ES LA VERSION ANTERIOR*/
    /*@Query("""
                SELECT COALESCE(SUM(
                    m.quantity - COALESCE(m.consumedQuantity, 0)
                ), 0)
                FROM InventoryMovement m
                WHERE m.type = 'ENTRY'
                  AND m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    BigDecimal getAvailableStock(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/

    @Query("""
                SELECT COALESCE(SUM(
                    m.quantity - COALESCE(m.consumedQuantity, 0)
                ), 0)
                FROM InventoryMovement m
                WHERE m.type = 'ENTRY'
                  AND m.status = com.tecnodestrezaconsulting.venta_facturacion.models.InventoryStatus.AVAILABLE
                  AND m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    BigDecimal getAvailableStock(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT m
                FROM InventoryMovement m
                WHERE m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    List<InventoryMovement> lockByProduct(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    /*@Query("""
                SELECT COALESCE(SUM(
                    CASE
                        WHEN m.type = 'ENTRY' THEN m.quantity
                        WHEN m.type = 'EXIT' THEN -m.quantity
                        ELSE 0
                    END
                ), 0)
                FROM InventoryMovement m
                WHERE m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    BigDecimal getPhysicalStock(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/

    @Query("""
                SELECT COALESCE(SUM(
                    CASE
                        WHEN m.type = 'ENTRY' THEN m.quantity
                        WHEN m.type = 'EXIT' THEN -m.quantity
                        ELSE 0
                    END
                ), 0)
                -
                COALESCE((
                    SELECT SUM(d.reservedQuantity - COALESCE(d.consumedQuantity, 0))
                    FROM InventoryReservationDetail d
                    JOIN d.reservation r
                    WHERE d.entry.product.id = :productId
                      AND (:variantId IS NULL OR d.entry.variant.id = :variantId)
                      AND r.status <> com.tecnodestrezaconsulting.venta_facturacion.models.ReservationStatus.CLOSED
                ), 0)
                FROM InventoryMovement m
                WHERE m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    BigDecimal getPhysicalStock(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    @Query("""
                SELECT
                    COALESCE(SUM(
                        CASE 
                            WHEN m.type = 'ENTRY' THEN m.quantity
                            WHEN m.type = 'EXIT' THEN -m.quantity
                            ELSE 0
                        END
                    ), 0)
                    -
                    COALESCE(SUM(
                        CASE 
                            WHEN r.status IN (
                                com.tecnodestrezaconsulting.venta_facturacion.models.ReservationStatus.RESERVED,
                                com.tecnodestrezaconsulting.venta_facturacion.models.ReservationStatus.PARTIALLY_USED,
                                com.tecnodestrezaconsulting.venta_facturacion.models.ReservationStatus.CONFIRMED,
                                com.tecnodestrezaconsulting.venta_facturacion.models.ReservationStatus.CONSUMED
                            )
                            THEN (d.reservedQuantity - COALESCE(d.consumedQuantity, 0))
                            ELSE 0
                        END
                    ), 0)
                FROM InventoryMovement m
                LEFT JOIN InventoryReservationDetail d 
                    ON d.entry.id = m.id
                LEFT JOIN d.reservation r
                WHERE m.product.id = :productId
                  AND (:variantId IS NULL OR m.variant.id = :variantId)
            """)
    BigDecimal getAvailableStockWithReservations(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );


    @Query("""
                SELECT COALESCE(SUM(ABS(m.quantity)), 0)
                FROM InventoryMovement m
                WHERE m.sourceEntry.id = :entryId
                  AND m.type = 'EXIT'
            """)
    BigDecimal sumExitsByEntry(@Param("entryId") Long entryId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT e
                FROM InventoryMovement e
                WHERE e.id = :id
            """)
    Optional<InventoryMovement> findByIdForUpdate(@Param("id") Long id);

    @Query("""
                SELECT COALESCE(SUM(ABS(m.quantity)), 0)
                FROM InventoryMovement m
                WHERE m.reservation.id = :reservationId
                  AND m.type = 'EXIT'
            """)
    BigDecimal sumExitQuantityByReservationId(@Param("reservationId") Long reservationId);

}