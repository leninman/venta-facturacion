package com.tecnodestrezaconsulting.venta_facturacion.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.models.InstallmentStatus;
import com.tecnodestrezaconsulting.venta_facturacion.models.SaleInstallment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SaleInstallmentRepository
        extends JpaRepository<SaleInstallment, Long> {

    List<SaleInstallment> findBySaleIdAndStatusOrderByDueDateAsc(
            Long saleId,
            InstallmentStatus status
    );

    List<SaleInstallment> findByStatus(
            InstallmentStatus status);

    List<SaleInstallment> findByStatusIn(List<InstallmentStatus> statuses);


}
