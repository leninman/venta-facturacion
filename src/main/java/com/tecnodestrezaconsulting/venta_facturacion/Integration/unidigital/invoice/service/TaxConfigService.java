package com.tecnodestrezaconsulting.venta_facturacion.Integration.unidigital.invoice.service;

import com.tecnodestrezaconsulting.venta_facturacion.models.CompanySettings;
import com.tecnodestrezaconsulting.venta_facturacion.repositories.CompanySettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/*@Service
@RequiredArgsConstructor
public class TaxConfigService {

    private final CompanySettingsRepository repository;

    public BigDecimal getIgtfPercentage() {

        CompanySettings config = repository.findById(1L)
                .orElseThrow(() ->
                        new IllegalStateException("Business config not found")
                );

        if (Boolean.FALSE.equals(config.getIgtfEnabled())) {
            return BigDecimal.ZERO;
        }

        return config.getIgtfPercentage() != null
                ? config.getIgtfPercentage().multiply(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
    }
}*/

@Service
@RequiredArgsConstructor
public class TaxConfigService {

    private final CompanySettingsRepository repository;

    public BigDecimal getIgtfPercentage() {

        CompanySettings config = repository.findById(1L)
                .orElseThrow(() ->
                        new IllegalStateException("Business config not found")
                );

        if (Boolean.FALSE.equals(config.getIgtfEnabled())) {
            return BigDecimal.ZERO;
        }

        return config.getIgtfPercentage() != null
                ? config.getIgtfPercentage()
                : BigDecimal.ZERO;
    }

}

