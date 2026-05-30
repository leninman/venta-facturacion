package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.repositories;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.models.CommercialOffice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CommercialOfficeRepository extends JpaRepository<CommercialOffice, Long> {

    Optional<CommercialOffice> findByStrongId(String strongId);

    List<CommercialOffice> findByCompanySettings_Id(Long companySettingsId);


}
