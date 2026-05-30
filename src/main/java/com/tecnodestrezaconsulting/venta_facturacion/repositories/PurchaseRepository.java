package com.tecnodestrezaconsulting.venta_facturacion.repositories;
import com.tecnodestrezaconsulting.venta_facturacion.models.DocumentStatus;
import com.tecnodestrezaconsulting.venta_facturacion.models.Purchase;
import com.tecnodestrezaconsulting.venta_facturacion.models.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

    // =========================================================
    // 🔹 Buscar por proveedor
    // =========================================================
    List<Purchase> findBySupplier_Id(Long supplierId);

    // =========================================================
    // 🔹 Buscar por rango de fechas
    // =========================================================
    List<Purchase> findByDateBetween(LocalDate startDate, LocalDate endDate);

    // =========================================================
    // 🔹 Buscar por estatus (IMPORTANTE: enum, no String)
    // =========================================================
    List<Purchase> findByStatus(DocumentStatus status);

    // =========================================================
    // 🔥 FIX IMPORTANTE: duplicado de factura (VENTAS ≠ COMPRAS)
    // =========================================================
    @Query("""
            SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END
            FROM Purchase p
            WHERE p.invoiceNumber = :invoiceNumber
            """)
    boolean existsByInvoiceNumber(@Param("invoiceNumber") String invoiceNumber);

    // =========================================================
    // 🔥 FACTURA ÚNICA POR PROVEEDOR (ERP CORRECTO)
    // =========================================================

    boolean existsBySupplierAndInvoiceNumber(Supplier supplier, String invoiceNumber);


}