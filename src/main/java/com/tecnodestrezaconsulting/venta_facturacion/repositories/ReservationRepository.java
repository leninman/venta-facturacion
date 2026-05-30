package com.tecnodestrezaconsulting.venta_facturacion.repositories;


import com.tecnodestrezaconsulting.venta_facturacion.models.InventoryReservation;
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
public interface ReservationRepository extends JpaRepository<InventoryReservation, Long> {

    // =========================================================
    // 🔒 LOCK (MANTENER - NECESARIO PARA CONCURRENCIA)
    // =========================================================
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT r
                FROM InventoryReservation r
                WHERE r.product.id = :productId
                AND r.status IN ('ACTIVE', 'CONFIRMED')
            """)
    List<InventoryReservation> lockActiveByProduct(@Param("productId") Long productId);

    // =========================================================
    // ⚠️ VALIDACIÓN SIMPLE (NO AFECTA STOCK)
    // =========================================================
    @Query("""
                SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
                FROM InventoryReservation r
                WHERE r.product.id = :productId
                AND (
                    (:variantId IS NULL AND r.variant IS NULL)
                    OR r.variant.id = :variantId
                )
                AND r.status = 'ACTIVE'
            """)
    boolean existsActiveByProductAndVariant(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );

    // =========================================================
    // 🔥 OBTENER RESERVA CONFIRMADA (PARA VENTAS CON RESERVA)
    // =========================================================
    @Query("""
                SELECT r
                FROM InventoryReservation r
                WHERE r.product.id = :productId
                AND (:variantId IS NULL OR r.variant.id = :variantId)
                AND r.status = 'CONFIRMED'
                ORDER BY r.reservationDate ASC
            """)
    Optional<InventoryReservation> findConfirmedByProductAndVariant(
            @Param("productId") Long productId,
            @Param("variantId") Long variantId
    );


    @Query("""
                SELECT COALESCE(SUM(r.reservedQuantity), 0)
                FROM InventoryReservation r
                WHERE r.product.id = :productId
                  AND r.status = 'RESERVED'
            """)
    BigDecimal getReservedQuantity(@Param("productId") Long productId);


}