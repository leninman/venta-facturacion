package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.DocumentStatus;
import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryReservationDetail;
import com.tecnodestrezaconsulting.venta_facturacion.models.ReservationStatus;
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
public interface InventoryReservationDetailRepository
        extends JpaRepository<InventoryReservationDetail, Long> {

    // =========================================================
    // DETALLES POR RESERVA
    // =========================================================
    //List<InventoryReservationDetail> findByReservationId(Long reservationId);

    // =========================================================
    // RESERVADO POR ENTRY (FIFO CORE)
    // =========================================================
    /*@Query("""
        SELECT COALESCE(SUM(
            GREATEST(COALESCE(d.reservedQuantity, 0), 0)
        ), 0)
        FROM InventoryReservationDetail d
        JOIN d.reservation r
        WHERE d.entry.id = :entryId
        AND r.status IN :statuses
    """)
    BigDecimal sumReservedByEntry(
            @Param("entryId") Long entryId,
            @Param("statuses") List<ReservationStatus> statuses
    );*/

    // =========================================================
    // RESERVADO POR PRODUCTO
    // =========================================================

    @Query("""
                SELECT COALESCE(SUM(d.reservedQuantity), 0)
                FROM InventoryReservationDetail d
                JOIN d.reservation r
                WHERE r.product.id = :productId
                  AND (:variantId IS NULL OR r.variant.id = :variantId)
                  AND r.status IN :statuses
            
            
            """)
    BigDecimal sumReservedByProduct(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId,
            @Param("statuses") List<ReservationStatus> statuses
    );
    /*EL QUE TENÍA ORIGINALMENTE*/
    /*@Query("""
                SELECT COALESCE(SUM(d.reservedQuantity - COALESCE(d.consumedQuantity, 0)), 0)
                FROM InventoryReservationDetail d
                JOIN d.reservation r
                WHERE r.product.id = :productId
                  AND (:variantId IS NULL OR r.variant.id = :variantId)
                  AND r.status IN :statuses
            """)
    BigDecimal sumReservedByProduct(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId,
            @Param("statuses") List<ReservationStatus> statuses
    );*/

    // =========================================================
    // LOCK DETALLES POR ENTRY (CONCURRENCIA)
    // =========================================================
    /*@Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d
        FROM InventoryReservationDetail d
        WHERE d.entry.id = :entryId
        AND d.reservation.status = 'RESERVED'
    """)
    List<InventoryReservationDetail> lockReservedByEntryId(
            @Param("entryId") Long entryId
    );*/

    // =========================================================
    // DETALLES ORDENADOS POR RESERVA (FIFO INTERNO)
    // =========================================================
    /*@Query("""
        SELECT d
        FROM InventoryReservationDetail d
        WHERE d.reservation.id = :reservationId
        ORDER BY d.id ASC
    """)
    List<InventoryReservationDetail> findByReservationIdOrderByIdAsc(
            @Param("reservationId") Long reservationId
    );*/

    // =========================================================
    // DISPONIBLE EN RESERVA
    // =========================================================
    /*@Query("""
        SELECT COALESCE(SUM(d.reservedQuantity), 0)
        FROM InventoryReservationDetail d
        WHERE d.reservation.id = :reservationId
    """)
    BigDecimal getAvailableReservedQuantity(
            @Param("reservationId") Long reservationId
    );*/

    @Query("""
                SELECT COUNT(d) > 0
                FROM InventoryReservationDetail d
                WHERE d.reservation.id = :reservationId
                  AND d.consumedQuantity > 0
            """)
    boolean existsConsumedQuantityByReservationId(
            @Param("reservationId") Long reservationId
    );

    @Query("""
                SELECT COALESCE(SUM(d.consumedQuantity), 0)
                FROM InventoryReservationDetail d
                WHERE d.reservation.id = :reservationId
                  AND d.entry.product.id = :productId
            """)
    BigDecimal sumConsumedByProduct(
            @Param("reservationId") Long reservationId,
            @Param("productId") Long productId
    );

    @Query("""
                SELECT COALESCE(SUM(d.consumedQuantity), 0)
                FROM InventoryReservationDetail d
                JOIN d.reservation r
                JOIN d.entry e
                WHERE r.id = :reservationId
                  AND e.product.id = :productId
                  AND (:variantId IS NULL OR e.variant.id = :variantId)
            """)
    BigDecimal sumConsumedByReservation(
            @Param("reservationId") Long reservationId,
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    /*@Query("""
                SELECT COALESCE(SUM(d.reservedQuantity - COALESCE(d.consumedQuantity, 0)), 0)
                FROM InventoryReservationDetail d
                JOIN d.reservation r
                WHERE d.entry.product.id = :productId
                  AND (:variantId IS NULL OR d.entry.variant.id = :variantId)
                  AND r.status IN :statuses
            """)
    BigDecimal sumBlockedByProduct(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId,
            @Param("statuses") List<ReservationStatus> statuses
    );*/


    @Query("""
                SELECT COALESCE(SUM(d.reservedQuantity), 0)
                FROM InventoryReservationDetail d
                JOIN d.reservation r
                WHERE d.entry.product.id = :productId
                  AND (:variantId IS NULL OR d.entry.variant.id = :variantId)
                  AND r.status <> com.tecnodestrezaconsulting.venta_facturacion.models.ReservationStatus.CLOSED
            """)
    BigDecimal sumBlockedByProduct(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );
    /*@Query("""
                SELECT COALESCE(SUM(d.reservedQuantity - COALESCE(d.consumedQuantity,0)),0)
                FROM InventoryReservationDetail d
                WHERE d.entry.product.id = :productId
                  AND (:variantId IS NULL OR d.entry.variant.id = :variantId)
                  AND d.fullyConsumed = false
            """)
    BigDecimal sumActiveBlocked(Long productId, Long variantId);*/

    /*@Query("""
                SELECT COALESCE(SUM(d.reservedQuantity - COALESCE(d.consumedQuantity,0)),0)
                FROM InventoryReservationDetail d
                WHERE d.reservation.id = :reservationId
                  AND d.entry.product.id = :productId
                  AND (:variantId IS NULL OR d.entry.variant.id = :variantId)
            """)
    BigDecimal sumAvailableByReservation(Long reservationId, Long productId, Long variantId);*/


    @Query("""
                SELECT d
                FROM InventoryReservationDetail d
                WHERE d.reservation.id = :reservationId
                  AND d.entry.product.id = :productId
                  AND (:variantId IS NULL OR d.entry.variant.id = :variantId)
                ORDER BY d.id ASC
            """)
    List<InventoryReservationDetail> findConsumableDetails(
            @Param("reservationId") Long reservationId,
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    @Query("""
                SELECT CASE WHEN COUNT(d) > 0 THEN true ELSE false END
                FROM InventoryReservationDetail d
                WHERE d.reservation.id = :reservationId
                  AND d.fullyConsumed = false
            """)
    boolean existsByReservationIdAndFullyConsumedFalse(@Param("reservationId") Long reservationId);

    @Query("""
                SELECT COALESCE(SUM(d.reservedQuantity - COALESCE(d.consumedQuantity, 0)), 0)
                FROM InventoryReservationDetail d
                WHERE d.reservation.id = :reservationId
                  AND d.entry.product.id = :productId
                  AND (:variantId IS NULL OR d.entry.variant.id = :variantId)
            """)
    BigDecimal sumAvailableByReservation(
            @Param("reservationId") Long reservationId,
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    @Query("""
                SELECT COALESCE(SUM(d.reservedQuantity - COALESCE(d.consumedQuantity, 0)), 0)
                FROM InventoryReservationDetail d
                WHERE d.entry.product.id = :productId
                  AND (:variantId IS NULL OR d.entry.variant.id = :variantId)
                  AND d.fullyConsumed = false
            """)
    BigDecimal sumActiveBlocked(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    /*@Query("""
                SELECT COALESCE(SUM(d.reservedQuantity - COALESCE(d.consumedQuantity, 0)), 0)
                FROM InventoryReservationDetail d
                JOIN d.reservation r
                JOIN r.sale s
                WHERE d.entry.product.id = :productId
                  AND (:variantId IS NULL OR d.entry.variant.id = :variantId)
                  AND (d.reservedQuantity - COALESCE(d.consumedQuantity, 0)) > 0
                  AND s.status <> 'POSTED'
            """)
    BigDecimal sumBlockedUntilPosted(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/

    @Query("""
                SELECT d
                FROM InventoryReservationDetail d
                WHERE d.reservation.id = :reservationId
                  AND d.entry.id = :entryId
            """)
    Optional<InventoryReservationDetail> findDetail(
            @Param("reservationId") Long reservationId,
            @Param("entryId") Long entryId
    );

}