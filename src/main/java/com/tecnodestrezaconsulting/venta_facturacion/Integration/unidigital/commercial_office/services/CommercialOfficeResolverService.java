package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.services;

import com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.commercial_office.models.CommercialOffice;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.CompanySettingsRepository;
import com.tecnodestrezaconsulting.venta_facturacion.models.CompanySettings;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommercialOfficeResolverService {

    private final CompanySettingsRepository companySettingsRepository;

    /**
     * Obtiene la sucursal por defecto del sistema
     * (primera oficina activa asociada a la empresa)
     */
    public String getDefaultStrongId() {

        CompanySettings settings = companySettingsRepository
                .findFirstByOrderByIdAsc()
                .orElseThrow(() -> new IllegalArgumentException("COMPANY_SETTINGS_NOT_FOUND"));

        return settings.getCommercialOffices()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("NO_COMMERCIAL_OFFICE_FOUND"))
                .getStrongId();
    }
}