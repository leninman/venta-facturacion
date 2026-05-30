package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Query("""
            SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
            FROM Sale s
            WHERE s.invoiceNumber = :invoiceNumber
            """)
    boolean existsByInvoiceNumber(@Param("invoiceNumber") String invoiceNumber);


    @Query("""
            SELECT s FROM Sale s
            JOIN FETCH s.items
            WHERE s.id = :id
            """)
    Optional<Sale> findByIdWithItems(@Param("id") Long id);
}
