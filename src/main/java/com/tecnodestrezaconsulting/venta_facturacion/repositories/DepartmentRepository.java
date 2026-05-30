package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.Attribute;
import com.tecnodestrezaconsulting.venta_facturacion.models.Department;
import com.tecnodestrezaconsulting.venta_facturacion.models.Division;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    Optional<Department> findByNameIgnoreCase(String name);
}
