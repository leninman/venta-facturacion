package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryReservation;
import com.tecnodestrezaconsulting.venta_facturacion.models.ReservationStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {

    // =========================================================
    // LOCK ACTIVE BY PRODUCT (SIN VARIANT)
    // =========================================================
    /*@Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM InventoryReservation r
        WHERE r.product.id = :productId
        AND r.status IN ('RESERVED', 'CONFIRMED')
    """)
    List<InventoryReservation> lockActiveByProduct(
            @Param("productId") Long productId
    );*/

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT r
    FROM InventoryReservation r
    WHERE r.product.id = :productId
    AND (:variantId IS NULL OR r.variant.id = :variantId)
    AND r.status IN ('RESERVED', 'CONFIRMED')
""")
    List<InventoryReservation> lockActiveByProduct(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );
    // =========================================================
    // LOCK BY RESERVATION CODE
    // =========================================================
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM InventoryReservation r
        WHERE r.reservationCode = :reservationCode
    """)
    Optional<InventoryReservation> findForUpdateByCode(
            @Param("reservationCode") String reservationCode
    );

    // =========================================================
    // EXISTS: SALE + PRODUCT + STATUS
    // =========================================================
    /*@Query("""
        SELECT COUNT(r) > 0
        FROM InventoryReservation r
        WHERE r.sale.id = :saleId
        AND r.product.id = :productId
        AND r.status IN :statuses
    """)
    boolean existsBySale_IdAndProduct_IdAndStatusIn(
            @Param("saleId") Long saleId,
            @Param("productId") Long productId,
            @Param("statuses") List<ReservationStatus> statuses
    );*/

    // =========================================================
    // FIND BY SALE
    // =========================================================
    //List<InventoryReservation> findBySale_Id(Long saleId);

    List<InventoryReservation> findByIdIn(List<Long> ids);


    // =========================================================
    // FIND AVAILABLE RESERVATIONS
    // =========================================================
    /*@Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM InventoryReservation r
        WHERE r.product.id = :productId
        AND (:variantId IS NULL OR r.variant.id = :variantId)
        AND r.sale IS NULL
        AND r.status = 'RESERVED'
        ORDER BY r.reservationDate ASC
    """)
    List<InventoryReservation> findAvailableByProductAndVariant(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );*/

    // =========================================================
    // SUM RESERVED
    // =========================================================
    @Query("""
        SELECT COALESCE(SUM(r.reservedQuantity), 0)
        FROM InventoryReservation r
        WHERE r.product.id = :productId
        AND r.status = 'RESERVED'
    """)
    BigDecimal getReservedQuantity(@Param("productId") Long productId);

    // =========================================================
    // FIND BY CODE
    // =========================================================
    @Query("""
        SELECT r
        FROM InventoryReservation r
        WHERE r.reservationCode = :code
    """)
    Optional<InventoryReservation> findByCode(@Param("code") String code);

    // =========================================================
    // EXISTS BLOCKING RESERVATION
    // =========================================================
    @Query("""
        SELECT COUNT(r) > 0
        FROM InventoryReservation r
        WHERE r.product.id = :productId
        AND (:variantId IS NULL OR r.variant.id = :variantId)
        AND r.status IN :statuses
    """)
    boolean existsBlockingReservation(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId,
            @Param("statuses") List<ReservationStatus> statuses
    );

    // =========================================================
    // ACTIVE BY PRODUCTS
    // =========================================================
    @Query("""
        SELECT DISTINCT r
        FROM InventoryReservation r
        JOIN r.details d
        JOIN d.entry e
        WHERE e.product.id IN :productIds
        AND r.status <> 'CLOSED'
    """)
    List<InventoryReservation> findActiveByProducts(
            @Param("productIds") List<Long> productIds
    );

    // =========================================================
    // DISPATCH BY SALE
    // =========================================================
    /*@Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT DISTINCT r
        FROM InventoryReservation r
        LEFT JOIN FETCH r.details d
        LEFT JOIN FETCH d.entry e
        WHERE r.sale.id = :saleId
        AND r.status <> 'CLOSED'
    """)
    List<InventoryReservation> findForDispatchBySaleId(
            @Param("saleId") Long saleId
    );*/

    // =========================================================
    // DISPATCH BY CODE
    // =========================================================
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r
        FROM InventoryReservation r
        LEFT JOIN FETCH r.details d
        LEFT JOIN FETCH d.entry e
        WHERE r.reservationCode = :code
        AND r.status <> 'CLOSED'
    """)
    List<InventoryReservation> findForDispatchByCode(
            @Param("code") String code
    );

    // =========================================================
    // FIND RESERVATION BY SALE
    // =========================================================
    /*@Query("""
        SELECT r
        FROM InventoryReservation r
        WHERE r.sale.id = :saleId
    """)
    Optional<InventoryReservation> findReservationBySaleId(
            @Param("saleId") Long saleId
    );*/
}