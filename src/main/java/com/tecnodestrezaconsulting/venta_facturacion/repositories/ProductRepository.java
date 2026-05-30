package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {


    @Query("SELECT DISTINCT p FROM Product p " +
            "LEFT JOIN FETCH p.variants v " +
            "LEFT JOIN FETCH v.attributeValues vav " +
            "LEFT JOIN FETCH vav.attributeValue av " +
            "LEFT JOIN FETCH av.attribute " +
            "WHERE p.id = :id AND p.active = true")
    Optional<Product> findByIdWithVariants(@Param("id") Long id);


    @Query("""
            SELECT DISTINCT p FROM Product p
            LEFT JOIN FETCH p.variants v
            LEFT JOIN FETCH v.attributeValues vav
            LEFT JOIN FETCH vav.attributeValue av
            LEFT JOIN FETCH av.attribute
            LEFT JOIN FETCH p.division
            LEFT JOIN FETCH p.department
            LEFT JOIN FETCH p.sector
            LEFT JOIN FETCH p.category
            LEFT JOIN FETCH p.family
            LEFT JOIN FETCH p.subfamily
            LEFT JOIN FETCH p.productLine
            LEFT JOIN FETCH p.brand
            LEFT JOIN FETCH p.unitOfMeasure
            WHERE p.active = true AND (
                LOWER(p.code) = LOWER(:filter) OR
                LOWER(p.name) LIKE LOWER(CONCAT('%', :filter, '%')) OR
                LOWER(p.description) LIKE LOWER(CONCAT('%', :filter, '%')) OR
                LOWER(p.code) LIKE LOWER(CONCAT('%', :filter, '%'))
            )
            """)
    List<Product> searchByNameDescriptionOrCode(@Param("filter") String filter);

}

